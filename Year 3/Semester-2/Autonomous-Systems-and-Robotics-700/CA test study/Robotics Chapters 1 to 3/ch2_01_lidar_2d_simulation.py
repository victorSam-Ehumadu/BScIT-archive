"""
ASR700  |  Chapter 2: Perception & Sensor Simulation
File:    ch2_01_lidar_2d_simulation.py
Topic:   Simulating a 2D LiDAR sensor in Python with Pygame (section 2.2.8).

NOTE: The study guide gives the maths, the algorithm steps and a screenshot of
the result for this simulation, but not the code listing. This file is a
complete implementation of exactly that maths and those algorithm steps.

INSTALL FIRST:   pip install pygame

THE BIG IDEA (a real-world picture)
-----------------------------------
LiDAR = "Light Detection and Ranging". Imagine standing in a dark room with a
laser pointer, turning on the spot and, for every degree you turn, measuring
how far the beam travels before it hits something. Dots at all the hit points
form a "point cloud": a dot-map of the walls around you. A self-driving car
does this thousands of times per second to see the road.

THE EQUATIONS (all from section 2.2.8, explained)
-------------------------------------------------

(1) A RAY from the sensor at (x0, y0) pointing at angle theta:
        x = x0 + t * cos(theta)
        y = y0 + t * sin(theta)
    t is simply "how far along the beam we are". At t = 0 we are at the sensor;
    at t = 100 we are 100 pixels away. cos and sin split the direction into a
    "how much across" and a "how much up/down" part.
    Example: theta = 0 degrees points straight right (cos = 1, sin = 0), so
    the beam only moves in x.

(2) A WALL (line segment) from (x1, y1) to (x2, y2):
        x = x1 + s * (x2 - x1)
        y = y1 + s * (y2 - y1)         with 0 <= s <= 1
    s = 0 is one end of the wall, s = 1 is the other end, s = 0.5 is the
    middle. If s falls outside 0..1, the beam would hit the infinite
    extension of the wall, not the wall itself, so it is a MISS.

(3) WHERE DO THEY MEET? Set the ray equal to the wall:
        t*cos(theta) - s*(x2 - x1) = x1 - x0
        t*sin(theta) - s*(y2 - y1) = y1 - y0
    Two equations, two unknowns (t and s). Solving them with Cramer's rule:
        det = cos(theta)*(y2 - y1) - sin(theta)*(x2 - x1)
        t   = ((x1 - x0)*(y2 - y1) - (y1 - y0)*(x2 - x1)) / det
        s   = ((x1 - x0)*sin(theta) - (y1 - y0)*cos(theta)) / det
    If det = 0 the beam runs PARALLEL to the wall and never meets it.
    The hit is valid only if  0 <= t <= max_range  AND  0 <= s <= 1.

(4) CLOSEST HIT: a beam may cross several walls. The real LiDAR sees the
    nearest one, so we keep the SMALLEST valid t.

(5) NO HIT: if nothing is found within range, the beam ends at max range:
        (x0 + max_range*cos(theta), y0 + max_range*sin(theta))

(6) THE ANGLES: with a field of view (FOV) and angular resolution,
        theta_i = start_angle + i * resolution
    For a 180 degree FOV at 1 degree resolution we fire 181 beams.

CONTROLS
--------
 Move the MOUSE   moves the LiDAR sensor
 LEFT/RIGHT keys  rotate the direction the sensor faces
 N                switch Gaussian measurement noise on/off (real sensors are noisy)
 ESC or close     quit

Run it with:   python ch2_01_lidar_2d_simulation.py
"""

import math
import random

# Pygame is only imported when we draw, so the maths functions in this file can
# be tested without a screen. (See run_simulation below.)


# ---------------------------------------------------------------------------
# 1. Sensor properties (the "datasheet" of our virtual LiDAR)
# ---------------------------------------------------------------------------
MAX_RANGE = 500          # farthest distance a beam can travel (pixels)
FOV_DEGREES = 180        # field of view: how wide an arc we scan
ANGULAR_RESOLUTION = 1   # degrees between neighbouring beams
NOISE_STD = 2.0          # standard deviation of Gaussian range noise (pixels)

# ---------------------------------------------------------------------------
# 2. The environment: obstacles stored as line segments ((x1, y1), (x2, y2))
#    Rectangles would simply be 4 segments.
# ---------------------------------------------------------------------------
OBSTACLES = [
    ((100, 132), (700, 132)),   # top wall
    ((100, 532), (700, 532)),   # bottom wall
    ((600, 232), (600, 432)),   # right-hand wall
    ((200, 232), (200, 432)),   # left-hand wall
    ((300, 182), (500, 182)),   # a short ledge
]

# ---------------------------------------------------------------------------
# 3. Ray / segment intersection (equation 3 above)
# ---------------------------------------------------------------------------
def ray_segment_intersection(x0, y0, theta, seg, max_range):
    """
    Find where a ray from (x0, y0) at angle theta (radians) meets a segment.

    Returns the distance t along the ray if there is a valid hit, else None.
    """
    (x1, y1), (x2, y2) = seg

    # Direction of the ray split into its x and y parts.
    cos_t = math.cos(theta)
    sin_t = math.sin(theta)

    # Length of the wall in x and y.
    dx = x2 - x1
    dy = y2 - y1

    # The determinant tells us whether the ray and the wall are parallel.
    det = cos_t * dy - sin_t * dx
    if abs(det) < 1e-12:
        return None                      # parallel: no single intersection point

    # Solve the two linear equations for t (distance on ray) and s (position on wall).
    t = ((x1 - x0) * dy - (y1 - y0) * dx) / det
    s = ((x1 - x0) * sin_t - (y1 - y0) * cos_t) / det

    # Valid only if the hit is in front of the sensor, within range,
    # and actually lies ON the wall (0 <= s <= 1).
    if 0 <= t <= max_range and 0 <= s <= 1:
        return t
    return None


# ---------------------------------------------------------------------------
# 4. Cast ONE ray against ALL obstacles (equations 4 and 5)
# ---------------------------------------------------------------------------
def cast_ray(x0, y0, theta, obstacles, max_range):
    """
    Return (hit_x, hit_y, hit_something) for one beam.
    We keep the closest valid hit. If nothing is hit, we return the point at
    maximum range.
    """
    closest_t = None

    for seg in obstacles:
        t = ray_segment_intersection(x0, y0, theta, seg, max_range)
        # Keep the smallest t: the nearest thing the beam touches.
        if t is not None and (closest_t is None or t < closest_t):
            closest_t = t

    if closest_t is None:
        # No hit: the beam travels its full length.
        return (x0 + max_range * math.cos(theta),
                y0 + max_range * math.sin(theta), False)

    return (x0 + closest_t * math.cos(theta),
            y0 + closest_t * math.sin(theta), True)


# ---------------------------------------------------------------------------
# 5. A full scan: fire every beam and collect the point cloud
# ---------------------------------------------------------------------------
def scan(x0, y0, heading_deg, obstacles, max_range=MAX_RANGE,
         fov_deg=FOV_DEGREES, resolution_deg=ANGULAR_RESOLUTION,
         noise_std=0.0):
    """
    Produce a point cloud.

    heading_deg: the direction the middle of the scan faces (0 = right).
    noise_std:   if > 0, add Gaussian noise to each measured distance, which
                 mimics the small errors of a real sensor.

    Returns a list of (x, y, theta_radians, hit) tuples.
    """
    points = []

    # Number of beams: e.g. 180 / 1 + 1 = 181.
    n_rays = int(fov_deg / resolution_deg) + 1

    # The scan is centred on the heading, so it starts half a FOV to one side.
    start_angle = heading_deg - fov_deg / 2

    for i in range(n_rays):
        # theta_i = start_angle + i * resolution  (equation 6), then to radians.
        theta = math.radians(start_angle + i * resolution_deg)
        hx, hy, hit = cast_ray(x0, y0, theta, obstacles, max_range)

        if noise_std > 0 and hit:
            # Measured distance = true distance + a small random error.
            true_d = math.hypot(hx - x0, hy - y0)
            noisy_d = max(0.0, random.gauss(true_d, noise_std))
            hx = x0 + noisy_d * math.cos(theta)
            hy = y0 + noisy_d * math.sin(theta)

        points.append((hx, hy, theta, hit))

    return points


# ---------------------------------------------------------------------------
# 6. Visualisation with Pygame
# ---------------------------------------------------------------------------
def run_simulation():
    import pygame

    pygame.init()
    width, height = 800, 640
    screen = pygame.display.set_mode((width, height))
    pygame.display.set_caption("2D LIDAR Simulation")
    clock = pygame.time.Clock()

    # Starting pose of the sensor.
    x0, y0 = 400, 332
    heading = 0.0            # degrees; 0 = facing right
    noise_on = False

    running = True
    while running:
        for event in pygame.event.get():
            if event.type == pygame.QUIT:
                running = False
            if event.type == pygame.KEYDOWN:
                if event.key == pygame.K_ESCAPE:
                    running = False
                if event.key == pygame.K_n:
                    noise_on = not noise_on

        # Mouse moves the sensor; arrow keys rotate it.
        x0, y0 = pygame.mouse.get_pos()
        keys = pygame.key.get_pressed()
        if keys[pygame.K_LEFT]:
            heading -= 2
        if keys[pygame.K_RIGHT]:
            heading += 2

        # Do the scan (the same function used in tests).
        points = scan(x0, y0, heading, OBSTACLES,
                      noise_std=NOISE_STD if noise_on else 0.0)

        # ----- Drawing -----
        screen.fill((0, 0, 0))                                   # black background

        for (a, b) in OBSTACLES:                                 # white walls
            pygame.draw.line(screen, (255, 255, 255), a, b, 2)

        for (px, py, _, _) in points:                            # green laser beams
            pygame.draw.line(screen, (0, 255, 0), (x0, y0), (px, py), 1)

        for (px, py, _, hit) in points:                          # blue point cloud
            if hit:                                              # (only real hits)
                pygame.draw.circle(screen, (0, 0, 255), (int(px), int(py)), 3)

        pygame.draw.circle(screen, (255, 0, 0), (int(x0), int(y0)), 6)   # red sensor

        pygame.display.flip()
        clock.tick(30)

    pygame.quit()


if __name__ == "__main__":
    run_simulation()
