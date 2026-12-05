"""
ASR700 - Chapter 2: Perception & Sensor Simulation
2D LiDAR Ray-Casting Simulator (Pygame)
=========================================================

This is a complete, runnable implementation of the 2D LiDAR simulation
described in section 2.2.8 of the study guide ("Simulation of 2D LIDAR").

What it demonstrates, mapped directly onto the theory:

    LIDAR properties   -> the LidarSensor class (position, max_range,
                           fov, angular_resolution)
    Obstacles          -> LineObstacle (walls) and RectObstacle (crates),
                           both stored as line segments underneath
    Ray casting        -> LidarSensor.scan() fires one ray per angle
                           step across the field of view and finds the
                           closest intersection with any obstacle
    Point cloud        -> the list of hit points returned by scan(),
                           drawn as bright dots and optionally kept on
                           screen frame after frame to build up a map
    Time-of-flight      -> time_of_flight_ns() takes the nearest hit's
                           geometric distance and runs d = (c*t)/2 in
                           reverse to report the real-world nanosecond
                           round-trip a physical LiDAR would measure --
                           shown live on the HUD each frame

Controls
--------
    W A S D / Arrow keys   move the LiDAR sensor
    Q / E                  rotate the sensor's heading (which way it faces)
    Mouse move             (in AIM mode) point the sensor at the cursor
    M                      toggle AIM mode (mouse-steered) on/off
    [ / ]                  decrease / increase field of view (FOV)
    - / =                  decrease / increase angular resolution (degrees
                            between rays -- lower number = more rays)
    Left click             add a new rectangular obstacle at the cursor
    Right click            add a new point to draw a wall (click twice to
                            place a wall segment between two points)
    C                      clear the accumulated point-cloud trail
    P                      toggle whether the point cloud persists
                            between frames (builds up a "map") or only
                            shows the current scan
    R                      reset the scene to the default obstacles
    ESC                    quit

Run it with:
    pip install pygame
    python lidar_simulation.py
"""

import math
import sys
import pygame

# ----------------------------------------------------------------------
# 1. CONFIGURATION
# ----------------------------------------------------------------------

SCREEN_WIDTH = 980
SCREEN_HEIGHT = 660
FPS = 60

# -- physics constants, used to turn on-screen pixel distances into a
#    genuine time-of-flight reading (see draw_hud / nearest-hit readout).
#    This is the reverse of the equation on the "Maths" slide:
#        d = (c * dt) / 2   -->   dt = (2 * d) / c
SPEED_OF_LIGHT_MPS = 299_792_458.0     # c, in metres per second
PIXELS_PER_METRE = 50.0                # scale of the simulated room

# -- colour palette (kept close to the slide deck's "blueprint" theme) --
COLOR_BG = (10, 25, 41)
COLOR_GRID = (24, 47, 68)
COLOR_WALL = (79, 209, 197)
COLOR_RECT = (62, 124, 151)
COLOR_RECT_FILL = (16, 41, 65)
COLOR_SENSOR = (255, 159, 28)
COLOR_RAY_MISS = (62, 124, 151, 60)
COLOR_RAY_HIT = (255, 159, 28, 90)
COLOR_POINT = (255, 159, 28)
COLOR_POINT_TRAIL = (79, 209, 197)
COLOR_TEXT = (234, 242, 248)
COLOR_MUTED = (127, 168, 192)
COLOR_FOV_EDGE = (127, 168, 192)

SENSOR_MOVE_SPEED = 240.0     # pixels per second
SENSOR_TURN_SPEED = 140.0     # degrees per second


# ----------------------------------------------------------------------
# 2. GEOMETRY HELPERS
# ----------------------------------------------------------------------

def time_of_flight_ns(distance_px):
    """
    This is the one equation the ray-casting geometry does NOT need, but
    a real LiDAR absolutely does: distance is normally measured by timing
    a pulse's round trip, not by solving line intersections.

        d = (c * dt) / 2      -- the physical equation
        dt = (2 * d) / c      -- solved for time, which is what we do here

    We already know `distance_px` from the geometric ray cast, so we
    convert it to metres using our scene's scale, then run the equation
    in reverse to report the nanosecond round-trip time a real sensor
    would have measured to get that same distance. This is purely a
    display calculation -- it has no effect on the ray casting itself,
    which is why it's kept separate from ray_segment_intersection().
    """
    distance_m = distance_px / PIXELS_PER_METRE
    seconds = (2.0 * distance_m) / SPEED_OF_LIGHT_MPS
    return seconds * 1e9  # convert seconds -> nanoseconds for readability


def ray_segment_intersection(origin, direction, seg_a, seg_b):
    """
    Cast a ray from `origin` in `direction` (a unit vector) and find
    where it intersects the line segment seg_a -> seg_b, if at all.

    This is the mathematical core of the whole simulation: every ray
    the LiDAR fires calls this once per obstacle segment, and we keep
    whichever intersection is closest to the sensor.

    Returns (distance, point) or (None, None) if there is no hit.
    """
    x1, y1 = origin
    x2, y2 = x1 + direction[0], y1 + direction[1]
    x3, y3 = seg_a
    x4, y4 = seg_b

    denom = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4)
    if abs(denom) < 1e-9:
        return None, None  # parallel lines -- no single intersection

    t = ((x1 - x3) * (y3 - y4) - (y1 - y3) * (x3 - x4)) / denom
    u = ((x1 - x3) * (y1 - y2) - (y1 - y3) * (x1 - x2)) / denom

    # t must be >= 0 (in front of the ray), u must be within the segment
    if t >= 0 and 0 <= u <= 1:
        hit_x = x1 + t * (x2 - x1)
        hit_y = y1 + t * (y2 - y1)
        distance = math.hypot(hit_x - x1, hit_y - y1)
        return distance, (hit_x, hit_y)

    return None, None


# ----------------------------------------------------------------------
# 3. OBSTACLES
# ----------------------------------------------------------------------

class LineObstacle:
    """A single wall, represented as one line segment."""

    def __init__(self, p1, p2):
        self.p1 = p1
        self.p2 = p2

    def segments(self):
        return [(self.p1, self.p2)]

    def draw(self, surface):
        pygame.draw.line(surface, COLOR_WALL, self.p1, self.p2, 3)


class RectObstacle:
    """A rectangular crate/box, decomposed into its four edge segments
    for ray casting, but drawn as a filled rectangle."""

    def __init__(self, x, y, w, h):
        self.rect = pygame.Rect(x, y, w, h)

    def segments(self):
        r = self.rect
        corners = [
            (r.left, r.top), (r.right, r.top),
            (r.right, r.bottom), (r.left, r.bottom),
        ]
        return [(corners[i], corners[(i + 1) % 4]) for i in range(4)]

    def draw(self, surface):
        pygame.draw.rect(surface, COLOR_RECT_FILL, self.rect)
        pygame.draw.rect(surface, COLOR_RECT, self.rect, 2)


def default_scene():
    """A small room with a few obstacles, so the demo is useful the
    moment it opens."""
    obstacles = []

    margin = 20
    w, h = SCREEN_WIDTH, SCREEN_HEIGHT
    # Outer walls (so rays don't fly off to infinity)
    obstacles.append(LineObstacle((margin, margin), (w - margin, margin)))
    obstacles.append(LineObstacle((w - margin, margin), (w - margin, h - margin)))
    obstacles.append(LineObstacle((w - margin, h - margin), (margin, h - margin)))
    obstacles.append(LineObstacle((margin, h - margin), (margin, margin)))

    # A few crates and an angled wall to make the scan interesting
    obstacles.append(RectObstacle(300, 150, 120, 90))
    obstacles.append(RectObstacle(600, 380, 100, 140))
    obstacles.append(RectObstacle(120, 420, 80, 80))
    obstacles.append(LineObstacle((450, 480), (720, 250)))

    return obstacles


# ----------------------------------------------------------------------
# 4. THE LIDAR SENSOR ITSELF
# ----------------------------------------------------------------------

class LidarSensor:
    """
    Models a 2D LiDAR sensor, matching the properties described in the
    study guide:

        position            (x, y) of the sensor
        heading_deg         which way the sensor is currently facing
        fov_deg             angular span of the scan, centred on heading
        angular_res_deg     degrees between each ray
        max_range           farthest a ray can travel before giving up
    """

    def __init__(self, x, y, heading_deg=0.0, fov_deg=180.0,
                 angular_res_deg=1.0, max_range=500.0):
        self.x = x
        self.y = y
        self.heading_deg = heading_deg
        self.fov_deg = fov_deg
        self.angular_res_deg = angular_res_deg
        self.max_range = max_range

    @property
    def position(self):
        return (self.x, self.y)

    def scan(self, obstacles):
        """
        Cast one ray for every angle step across the field of view and
        return the resulting point cloud.

        Returns a list of dicts, one per ray:
            {
                "angle_deg": the absolute angle this ray was fired at,
                "point":     (x, y) where the ray ended (hit or max range),
                "distance":  how far the ray travelled,
                "hit":       True if it struck an obstacle, False if it
                             simply reached max_range with nothing there
            }
        """
        # Flatten every obstacle into a single list of line segments --
        # this is the "obstacle" list the algorithm design section refers to.
        segments = []
        for obstacle in obstacles:
            segments.extend(obstacle.segments())

        half_fov = self.fov_deg / 2.0
        start_angle = self.heading_deg - half_fov
        end_angle = self.heading_deg + half_fov

        points = []
        angle = start_angle
        # Guard against a zero or negative resolution crashing the loop
        step = max(self.angular_res_deg, 0.1)

        while angle <= end_angle + 1e-6:
            rad = math.radians(angle)
            direction = (math.cos(rad), math.sin(rad))

            closest_distance = self.max_range
            closest_point = (
                self.x + direction[0] * self.max_range,
                self.y + direction[1] * self.max_range,
            )
            hit = False

            for seg_a, seg_b in segments:
                distance, point = ray_segment_intersection(
                    self.position, direction, seg_a, seg_b
                )
                if distance is not None and distance < closest_distance:
                    closest_distance = distance
                    closest_point = point
                    hit = True

            points.append({
                "angle_deg": angle,
                "point": closest_point,
                "distance": closest_distance,
                "hit": hit,
            })
            angle += step

        return points


# ----------------------------------------------------------------------
# 5. DRAWING HELPERS
# ----------------------------------------------------------------------

def draw_grid(surface):
    """A faint background grid, purely cosmetic, to match the lecture
    slides' blueprint look."""
    step = 40
    for x in range(0, SCREEN_WIDTH, step):
        pygame.draw.line(surface, COLOR_GRID, (x, 0), (x, SCREEN_HEIGHT))
    for y in range(0, SCREEN_HEIGHT, step):
        pygame.draw.line(surface, COLOR_GRID, (0, y), (SCREEN_WIDTH, y))


def draw_scan(surface, sensor, scan_points, show_rays=True):
    """Draw the rays and the resulting point cloud for one scan."""
    ray_layer = pygame.Surface((SCREEN_WIDTH, SCREEN_HEIGHT), pygame.SRCALPHA)

    for reading in scan_points:
        colour = COLOR_RAY_HIT if reading["hit"] else COLOR_RAY_MISS
        if show_rays:
            pygame.draw.line(ray_layer, colour, sensor.position, reading["point"], 1)
        if reading["hit"]:
            pygame.draw.circle(ray_layer, COLOR_POINT + (255,),
                                (int(reading["point"][0]), int(reading["point"][1])), 3)

    surface.blit(ray_layer, (0, 0))


def draw_point_cloud_trail(surface, trail):
    """Draw previously recorded hit points as a fading, persistent map."""
    for point in trail:
        pygame.draw.circle(surface, COLOR_POINT_TRAIL,
                            (int(point[0]), int(point[1])), 2)


def draw_sensor(surface, sensor):
    pygame.draw.circle(surface, COLOR_SENSOR,
                        (int(sensor.x), int(sensor.y)), 8)
    pygame.draw.circle(surface, COLOR_BG,
                        (int(sensor.x), int(sensor.y)), 8, 2)

    # Small heading indicator line
    rad = math.radians(sensor.heading_deg)
    tip = (sensor.x + math.cos(rad) * 20, sensor.y + math.sin(rad) * 20)
    pygame.draw.line(surface, COLOR_SENSOR, sensor.position, tip, 2)

    # Field-of-view edge lines (dashed effect via short segments)
    for edge_angle in (sensor.heading_deg - sensor.fov_deg / 2,
                        sensor.heading_deg + sensor.fov_deg / 2):
        rad = math.radians(edge_angle)
        end = (sensor.x + math.cos(rad) * sensor.max_range,
               sensor.y + math.sin(rad) * sensor.max_range)
        pygame.draw.line(surface, COLOR_FOV_EDGE, sensor.position, end, 1)


def draw_hud(surface, font, small_font, sensor, num_rays, fps, persist, scan_points):
    hits = [r for r in scan_points if r["hit"]]
    if hits:
        nearest = min(hits, key=lambda r: r["distance"])
        nearest_m = nearest["distance"] / PIXELS_PER_METRE
        tof = time_of_flight_ns(nearest["distance"])
        nearest_line = (f"nearest hit: {nearest['distance']:.0f} px  ->  "
                         f"{nearest_m:.2f} m  ->  time-of-flight = 2d/c = {tof:.1f} ns")
    else:
        nearest_line = "nearest hit: none in range"

    lines = [
        f"position: ({sensor.x:.0f}, {sensor.y:.0f})   heading: {sensor.heading_deg % 360:.0f} deg",
        f"fov: {sensor.fov_deg:.0f} deg   angular_resolution: {sensor.angular_res_deg:.1f} deg"
        f"   rays_per_scan: {num_rays}",
        f"max_range: {sensor.max_range:.0f} px   point_cloud_persist: {'ON' if persist else 'OFF'}"
        f"   fps: {fps:.0f}",
        nearest_line,
    ]
    y = 10
    for line in lines:
        text_surf = font.render(line, True, COLOR_TEXT)
        surface.blit(text_surf, (16, y))
        y += 22

    help_text = ("WASD/Arrows move   Q/E rotate   M mouse-aim   [ ] fov   "
                 "- = resolution   L-click rect   R-click wall pts   "
                 "C clear trail   P persist   R reset   ESC quit")
    help_surf = small_font.render(help_text, True, COLOR_MUTED)
    surface.blit(help_surf, (16, SCREEN_HEIGHT - 24))


# ----------------------------------------------------------------------
# 6. MAIN LOOP
# ----------------------------------------------------------------------

def main():
    pygame.init()
    pygame.display.set_caption("ASR700 - 2D LiDAR Ray-Cast Simulation")
    screen = pygame.display.set_mode((SCREEN_WIDTH, SCREEN_HEIGHT))
    clock = pygame.time.Clock()

    font = pygame.font.SysFont("consolas", 16)
    small_font = pygame.font.SysFont("consolas", 13)

    obstacles = default_scene()
    sensor = LidarSensor(
        x=SCREEN_WIDTH * 0.25,
        y=SCREEN_HEIGHT * 0.5,
        heading_deg=0.0,
        fov_deg=180.0,
        angular_res_deg=1.0,
        max_range=520.0,
    )

    point_cloud_trail = []
    persist_trail = True
    show_rays = True
    aim_with_mouse = False
    pending_wall_point = None  # holds the first click when drawing a wall

    running = True
    while running:
        dt = clock.tick(FPS) / 1000.0  # seconds since last frame

        # ---------------- EVENTS ----------------
        for event in pygame.event.get():
            if event.type == pygame.QUIT:
                running = False

            elif event.type == pygame.KEYDOWN:
                if event.key == pygame.K_ESCAPE:
                    running = False
                elif event.key == pygame.K_m:
                    aim_with_mouse = not aim_with_mouse
                elif event.key == pygame.K_c:
                    point_cloud_trail.clear()
                elif event.key == pygame.K_p:
                    persist_trail = not persist_trail
                elif event.key == pygame.K_r:
                    obstacles = default_scene()
                    point_cloud_trail.clear()
                elif event.key == pygame.K_LEFTBRACKET:
                    sensor.fov_deg = max(5.0, sensor.fov_deg - 5.0)
                elif event.key == pygame.K_RIGHTBRACKET:
                    sensor.fov_deg = min(360.0, sensor.fov_deg + 5.0)
                elif event.key in (pygame.K_MINUS, pygame.K_KP_MINUS):
                    sensor.angular_res_deg = max(0.2, sensor.angular_res_deg - 0.2)
                elif event.key in (pygame.K_EQUALS, pygame.K_KP_EQUALS, pygame.K_PLUS):
                    sensor.angular_res_deg = min(10.0, sensor.angular_res_deg + 0.2)

            elif event.type == pygame.MOUSEBUTTONDOWN:
                mx, my = pygame.mouse.get_pos()
                if event.button == 1:  # left click -> drop a rectangle obstacle
                    obstacles.append(RectObstacle(mx - 25, my - 25, 50, 50))
                elif event.button == 3:  # right click -> place a wall point
                    if pending_wall_point is None:
                        pending_wall_point = (mx, my)
                    else:
                        obstacles.append(LineObstacle(pending_wall_point, (mx, my)))
                        pending_wall_point = None

        # ---------------- CONTINUOUS INPUT ----------------
        keys = pygame.key.get_pressed()
        move = SENSOR_MOVE_SPEED * dt
        if keys[pygame.K_w] or keys[pygame.K_UP]:
            sensor.y -= move
        if keys[pygame.K_s] or keys[pygame.K_DOWN]:
            sensor.y += move
        if keys[pygame.K_a] or keys[pygame.K_LEFT]:
            sensor.x -= move
        if keys[pygame.K_d] or keys[pygame.K_RIGHT]:
            sensor.x += move

        if aim_with_mouse:
            mx, my = pygame.mouse.get_pos()
            sensor.heading_deg = math.degrees(
                math.atan2(my - sensor.y, mx - sensor.x)
            )
        else:
            turn = SENSOR_TURN_SPEED * dt
            if keys[pygame.K_q]:
                sensor.heading_deg -= turn
            if keys[pygame.K_e]:
                sensor.heading_deg += turn

        # Keep the sensor inside the window
        sensor.x = max(30, min(SCREEN_WIDTH - 30, sensor.x))
        sensor.y = max(30, min(SCREEN_HEIGHT - 30, sensor.y))

        # ---------------- SCAN ----------------
        scan_points = sensor.scan(obstacles)
        if persist_trail:
            for reading in scan_points:
                if reading["hit"]:
                    point_cloud_trail.append(reading["point"])
            # Keep the trail from growing forever
            if len(point_cloud_trail) > 12000:
                point_cloud_trail = point_cloud_trail[-12000:]

        # ---------------- DRAW ----------------
        screen.fill(COLOR_BG)
        draw_grid(screen)

        if persist_trail:
            draw_point_cloud_trail(screen, point_cloud_trail)

        for obstacle in obstacles:
            obstacle.draw(screen)

        draw_scan(screen, sensor, scan_points, show_rays=show_rays)
        draw_sensor(screen, sensor)

        if pending_wall_point is not None:
            pygame.draw.circle(screen, COLOR_WALL, pending_wall_point, 5, 1)

        num_rays = len(scan_points)
        draw_hud(screen, font, small_font, sensor, num_rays, clock.get_fps(), persist_trail, scan_points)

        pygame.display.flip()

    pygame.quit()
    sys.exit()


if __name__ == "__main__":
    main()