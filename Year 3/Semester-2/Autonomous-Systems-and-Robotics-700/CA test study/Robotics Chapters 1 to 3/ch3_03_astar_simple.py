"""
ASR700  |  Chapter 3: Motion Planning & Pathfinding
File:    ch3_03_astar_simple.py
Topic:   A* ("A-star") pathfinding on a 2D grid, the simple version.

THE BIG IDEA (a real-world picture)
-----------------------------------
Dijkstra explores in every direction, like ripples spreading from a stone
dropped in a pond. A* is smarter: it has a GOAL and uses a hunch to lean
towards it. Imagine walking across campus to the library. You do not check
every path behind you; you prefer steps that take you closer to the library.

THE KEY EQUATION
----------------
        f(n) = g(n) + h(n)

 g(n) = the REAL cost already spent from the start to square n
        (like the kilometres you have already walked).
 h(n) = the ESTIMATED cost left from n to the goal. This estimate is called a
        HEURISTIC (like a quick glance at the map: "about 600 m to go").
 f(n) = the estimated TOTAL cost of a route that passes through n.

A* always expands the square with the LOWEST f(n) next.

Example: you have walked 4 blocks (g = 4) and the library looks 3 blocks away
as the crow flies (h = 3). Then f = 4 + 3 = 7. A square with g = 2 and h = 8
has f = 10, so A* prefers the first square.

MANHATTAN DISTANCE (our heuristic here)
---------------------------------------
h = |row1 - row2| + |col1 - col2|

It is how a taxi drives on a city grid: only along streets, never diagonally.
From (0, 0) to (3, 4) you need 3 blocks down + 4 blocks across = 7.
A* stays OPTIMAL (always finds the shortest path) as long as h never
OVERESTIMATES the true remaining cost. Manhattan distance never does on a grid
with 4-way movement.

GRID KEY
--------
 0 = walkable        1 = obstacle (wall)
 S = start, G = goal, * = path, [] = obstacle, . = empty

Run it with:   python ch3_03_astar_simple.py
"""

import heapq   # priority queue: always gives us the lowest-f square first


def astar(grid, start, goal):
    """
    Simple A* pathfinding algorithm for 2D grids.

    Args:
        grid:  2D list where 0 = walkable, 1 = obstacle
        start: starting position as (row, col)
        goal:  goal position as (row, col)

    Returns:
        List of (row, col) positions from start to goal, or None if no path.
    """

    def heuristic(pos1, pos2):
        """Manhattan distance heuristic: blocks across + blocks down."""
        return abs(pos1[0] - pos2[0]) + abs(pos1[1] - pos2[1])

    def get_neighbors(pos):
        """Return the valid squares we can step to (up, down, left, right)."""
        row, col = pos
        neighbors = []

        # (-1, 0) = up one row, (1, 0) = down, (0, -1) = left, (0, 1) = right
        for dr, dc in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
            new_row, new_col = row + dr, col + dc

            # Must be inside the grid AND not a wall.
            if (0 <= new_row < len(grid) and
                    0 <= new_col < len(grid[0]) and
                    grid[new_row][new_col] == 0):
                
                neighbors.append((new_row, new_col))

        return neighbors

    # The "open list" holds squares waiting to be explored, ordered by f.
    # Each entry is (f_cost, g_cost, position, path_so_far).
    # heapq compares the first item first, so the lowest f comes out first.
    open_list = [(0, 0, start, [start])]

    # Best g_cost we have found so far for each square we have visited.
    visited = {}

    while open_list:
        # Take the most promising square (lowest f).
        f_cost, g_cost, current_pos, path = heapq.heappop(open_list)

        # If we already reached this square just as cheaply (or cheaper), skip.
        if current_pos in visited and visited[current_pos] <= g_cost:
            continue

        # Record the cost of the best way we know to reach this square.
        visited[current_pos] = g_cost

        # Reached the goal? The path we carried along is the answer.
        if current_pos == goal:
            return path

        # Otherwise, look at every square we can step to from here.
        for neighbor in get_neighbors(current_pos):
            # Every step costs 1, so g grows by 1.
            new_g_cost = g_cost + 1

            # Skip if we have already found a route this good or better.
            if neighbor in visited and visited[neighbor] <= new_g_cost:
                continue

            # f = g + h: real cost so far plus estimated cost remaining.
            h_cost = heuristic(neighbor, goal)
            new_f_cost = new_g_cost + h_cost

            # Extend the path and queue this neighbour for later.
            new_path = path + [neighbor]
            heapq.heappush(open_list, (new_f_cost, new_g_cost, neighbor, new_path))

    # The open list ran empty without reaching the goal: no route exists.
    return None


def print_grid_with_path(grid, path=None):
    """Print the grid in text form, with the path drawn on top if given."""
    if path is None:
        path = []

    path_set = set(path)   # a set makes "is this square on the path?" fast
    for i, row in enumerate(grid):
        line = ""
        for j, cell in enumerate(row):
            pos = (i, j)
            if pos in path_set:
                if pos == path[0]:
                    line += "S "      # Start
                elif pos == path[-1]:
                    line += "G "      # Goal
                else:
                    line += "* "      # Path
            elif cell == 1:
                line += "[]"          # Obstacle
            else:
                line += ". "          # Empty space
        print(line)


# ---------------------------------------------------------------------------
# Example usage
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    # 0 = walkable, 1 = obstacle
    test_grid = [
        [0, 0, 0, 1, 0, 0, 0],
        [0, 1, 0, 1, 0, 1, 0],
        [0, 1, 0, 0, 0, 1, 0],
        [0, 0, 0, 1, 1, 1, 0],
        [1, 1, 0, 0, 0, 0, 0],
        [0, 0, 0, 1, 1, 1, 1],
        [0, 0, 0, 0, 0, 0, 0]
    ]

    start_pos = (0, 0)   # top-left corner
    goal_pos = (6, 6)    # bottom-right corner

    print("Simple A* Algorithm Demo")
    print("=" * 30)
    print("Original Grid:")
    print_grid_with_path(test_grid)

    path = astar(test_grid, start_pos, goal_pos)

    if path:
        print(f"\nPath found! Length: {len(path)} steps")
        print("Grid with path:")
        print_grid_with_path(test_grid, path)

        print("\nPath coordinates:")
        for i, pos in enumerate(path):
            print(f"  Step {i}: {pos}")
    else:
        print("\nNo path found!")

    # Test an impossible case ON PURPOSE: a solid wall across the middle.
    print("\n" + "=" * 30)
    print("Testing impossible path:")

    blocked_grid = [
        [0, 0, 0],
        [1, 1, 1],   # wall blocking the way
        [0, 0, 0]
    ]

    print_grid_with_path(blocked_grid)

    impossible_path = astar(blocked_grid, (0, 0), (2, 2))

    if impossible_path:
        print("Path found:")
        print_grid_with_path(blocked_grid, impossible_path)
    else:
        print("No path found (as expected)")
