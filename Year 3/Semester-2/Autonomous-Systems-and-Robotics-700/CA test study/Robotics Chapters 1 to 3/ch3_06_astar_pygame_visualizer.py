"""
ASR700  |  Chapter 3: Motion Planning & Pathfinding
File:    ch3_06_astar_pygame_visualizer.py
Topic:   An interactive A* visualiser built with Pygame. You draw the map with
         your mouse and WATCH the algorithm think.

INSTALL FIRST:   pip install pygame

CONTROLS (from the study guide)
-------------------------------
 Left mouse click   1st click = START (orange), 2nd click = GOAL (turquoise),
                    every click after that = OBSTACLE (black)
 Right mouse click  erase a square
 Spacebar           run A*
 C key              clear the whole board

WHAT THE COLOURS MEAN
---------------------
 Orange     start                      Turquoise  goal
 Black      obstacle (wall)            Green      "open" squares: found, waiting to be explored
 Red        "closed" squares: finished  Purple     the final shortest path

THE ALGORITHM (same idea as ch3_03 and ch3_04)
----------------------------------------------
        f(n) = g(n) + h(n)
   g = steps taken so far, h = Manhattan distance to the goal.
Watch how the green/red region stretches towards the goal instead of spreading
evenly in all directions. That "leaning towards the goal" is the heuristic h
at work. Dijkstra would spread out like ripples in a pond.

Run it with:   python ch3_06_astar_pygame_visualizer.py
"""

import pygame
from queue import PriorityQueue   # a ready-made priority queue (lowest first)

# ----- Configuration ---------------------------------------------------------
WIDTH = 500    # window is WIDTH x WIDTH pixels
ROWS = 25      # the board is ROWS x ROWS squares, so each square is 20 px

# ----- Colours as (Red, Green, Blue), each 0-255 -----------------------------
WHITE = (255, 255, 255)       # empty square
BLACK = (0, 0, 0)             # obstacle
GREEN = (0, 255, 0)           # open (discovered, waiting)
RED = (255, 0, 0)             # closed (finished)
ORANGE = (255, 165, 0)        # start
TURQUOISE = (64, 224, 208)    # goal
PURPLE = (128, 0, 128)        # final path


# ----- Spot class: one square on the board -----------------------------------
class Spot:
    def __init__(self, row, col, size):
        self.row = row
        self.col = col
        self.size = size           # width/height of the square in pixels
        self.color = WHITE         # the colour doubles as the square's "state"
        self.neighbors = []        # squares we can step to (filled in later)

    def pos(self):
        """Return (row, col). Used by the heuristic."""
        return self.row, self.col

    def draw(self, win):
        """Paint this square onto the window."""
        pygame.draw.rect(
            win,
            self.color,
            (self.col * self.size, self.row * self.size, self.size, self.size)
        )

    def update_neighbors(self, grid):
        """
        Work out which of the 4 surrounding squares we can walk to:
        down, up, right, left. They must be on the board and not black walls.
        """
        self.neighbors = [
            grid[r][c]
            for r, c in [
                (self.row + 1, self.col),
                (self.row - 1, self.col),
                (self.row, self.col + 1),
                (self.row, self.col - 1)
            ]
            if 0 <= r < ROWS and 0 <= c < ROWS and grid[r][c].color != BLACK
        ]

    # Two Spots are equal if they are at the same row and column.
    def __eq__(self, other):
        return isinstance(other, Spot) and self.row == other.row and self.col == other.col

    # Needed so Spots can be used as dictionary keys / in sets.
    def __hash__(self):
        return hash((self.row, self.col))


# ----- Heuristic -------------------------------------------------------------
def h(a, b):
    """Manhattan distance between two (row, col) points."""
    return abs(a[0] - b[0]) + abs(a[1] - b[1])


# ----- Reconstruct Path ------------------------------------------------------
def reconstruct(came_from, current):
    """Walk back from the goal to the start, painting the route purple."""
    while current in came_from:
        current = came_from[current]
        # Do not repaint the start (orange) or goal (turquoise).
        if current.color not in (ORANGE, TURQUOISE):
            current.color = PURPLE


# ----- A* Algorithm ----------------------------------------------------------
def astar(draw, grid, start, end):
    """
    A* that redraws the board after each step so we can watch it work.

    Args:
        draw: a function that redraws the screen (so we see progress)
        grid: the 2D list of Spot objects
        start, end: the start and goal Spots
    Returns:
        True if a path was found, otherwise False.
    """
    count = 0   # a tie-breaker: if two squares have the same f, the older one goes first
    open_set = PriorityQueue()
    open_set.put((0, count, start))   # (f_score, tie_breaker, square)
    came_from = {}                    # breadcrumbs: square -> square we came from

    # g = cheapest known cost from the start to each square (infinity = unknown).
    g = {spot: float("inf") for row in grid for spot in row}
    g[start] = 0

    # f = g + h for each square. For the start, g is 0 so f is just h.
    f = {spot: float("inf") for row in grid for spot in row}
    f[start] = h(start.pos(), end.pos())

    # PriorityQueue cannot answer "is X inside?" quickly, so we keep a set too.
    open_set_hash = {start}

    while not open_set.empty():
        current = open_set.get()[2]       # take the square with the lowest f
        open_set_hash.remove(current)

        # Goal reached: paint the path and report success.
        if current == end:
            reconstruct(came_from, end)
            return True

        for neighbor in current.neighbors:
            temp_g = g[current] + 1       # one more step than the current square

            # Found a cheaper way to reach this neighbour?
            if temp_g < g[neighbor]:
                came_from[neighbor] = current
                g[neighbor] = temp_g
                f[neighbor] = temp_g + h(neighbor.pos(), end.pos())   # f = g + h

                if neighbor not in open_set_hash:
                    count += 1
                    open_set.put((f[neighbor], count, neighbor))
                    open_set_hash.add(neighbor)
                    # Mark as "open" (green), but keep start/goal colours.
                    if neighbor.color not in (ORANGE, TURQUOISE):
                        neighbor.color = GREEN

        draw()   # show the user what changed

        # We are finished with 'current', so paint it red (closed).
        if current != start:
            current.color = RED

    return False   # open set emptied without reaching the goal: no path


# ----- Utility Functions -----------------------------------------------------
def make_grid():
    """Create the ROWS x ROWS board of empty Spots."""
    return [[Spot(i, j, WIDTH // ROWS) for j in range(ROWS)] for i in range(ROWS)]


def draw(win, grid):
    """Clear the window, paint every square, then show the new frame."""
    win.fill(WHITE)
    for row in grid:
        for spot in row:
            spot.draw(win)
    pygame.display.update()


def get_clicked(pos):
    """Convert a mouse position in pixels into a (row, col) board square."""
    gap = WIDTH // ROWS
    x, y = pos
    return y // gap, x // gap   # y gives the row, x gives the column


# ----- Main Loop -------------------------------------------------------------
def main():
    # Window creation lives inside main() so that merely importing this file
    # does not open a window.
    pygame.init()
    win = pygame.display.set_mode((WIDTH, WIDTH))
    pygame.display.set_caption("Simple A* Visualization")

    grid = make_grid()
    start = None
    end = None
    clock = pygame.time.Clock()
    run = True

    while run:
        clock.tick(60)       # cap at 60 frames per second
        draw(win, grid)

        for e in pygame.event.get():
            # Window closed with the X button.
            if e.type == pygame.QUIT:
                run = False

            # LEFT mouse button: place start, then goal, then obstacles.
            if pygame.mouse.get_pressed()[0]:
                r, c = get_clicked(pygame.mouse.get_pos())
                spot = grid[r][c]
                if not start:
                    start = spot
                    spot.color = ORANGE
                elif not end and spot != start:
                    end = spot
                    spot.color = TURQUOISE
                elif spot != end and spot != start:
                    spot.color = BLACK

            # RIGHT mouse button: erase a square.
            elif pygame.mouse.get_pressed()[2]:
                r, c = get_clicked(pygame.mouse.get_pos())
                spot = grid[r][c]
                spot.color = WHITE
                if spot == start:
                    start = None
                elif spot == end:
                    end = None

            # Keyboard presses.
            if e.type == pygame.KEYDOWN:
                # SPACE: run A* (only if both start and goal exist).
                if e.key == pygame.K_SPACE and start and end:
                    for row in grid:
                        for spot in row:
                            spot.update_neighbors(grid)
                    astar(lambda: draw(win, grid), grid, start, end)

                # C: clear the board.
                if e.key == pygame.K_c:
                    grid = make_grid()
                    start, end = None, None
                    draw(win, grid)

    pygame.quit()


# ----- Run Program -----------------------------------------------------------
if __name__ == "__main__":
    main()
