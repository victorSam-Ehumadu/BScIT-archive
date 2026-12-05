"""
ASR700  |  Chapter 3: Motion Planning & Pathfinding
File:    ch3_04_astar_manhattan.py
Topic:   A* on a 10x10 grid with a wall, using the Manhattan distance
         heuristic. This is the "compact" version: it uses a `came_from`
         dictionary instead of carrying a whole path inside every queue entry.

REAL-WORLD PICTURE
------------------
A delivery robot in a warehouse must get from the loading bay (S) to a shelf
(G). A row of boxes (the wall) blocks the direct line, so it must walk around.

THE EQUATION (same as ch3_03)
-----------------------------
        f(n) = g(n) + h(n)
   g = steps already taken, h = Manhattan distance still to go.

WHY `came_from` INSTEAD OF STORING THE PATH IN EVERY ENTRY?
-----------------------------------------------------------
Copying a whole list of steps every time we queue a square wastes memory.
Instead we only write a note: "I reached square X from square Y".
When we arrive at the goal we follow those notes backwards, like retracing
your steps using a trail of breadcrumbs.

Run it with:   python ch3_04_astar_manhattan.py
"""

import heapq


def heuristic(a, b):
    """Manhattan distance: how many blocks across plus how many blocks down."""
    return abs(a[0] - b[0]) + abs(a[1] - b[1])


def astar(grid, start, goal):
    """
    A* pathfinding on a grid (0 = free, 1 = obstacle).
    Returns the path as a list of (row, col) squares AFTER the start square,
    ending at the goal, or None if there is no path.
    """
    open_list = []                          # priority queue of (f_score, node)
    heapq.heappush(open_list, (0, start))   # start with f_score = 0
    came_from = {}                          # breadcrumbs: node -> where we came from
    g_score = {start: 0}                    # cheapest known cost from start to each node

    while open_list:
        # Take the node with the lowest f_score. The "_" means we ignore the
        # f value itself and only keep the position.
        _, current = heapq.heappop(open_list)

        # If we have arrived, rebuild the path by following the breadcrumbs.
        if current == goal:
            path = []
            while current in came_from:
                path.append(current)
                current = came_from[current]
            return path[::-1]               # reverse: we built it goal -> start

        # Try the four neighbours: up, down, left, right.
        for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
            neighbor = (current[0] + dx, current[1] + dy)

            # Must be inside the grid and not an obstacle.
            if (0 <= neighbor[0] < len(grid) and
                    0 <= neighbor[1] < len(grid[0]) and
                    grid[neighbor[0]][neighbor[1]] == 0):

                temp_g = g_score[current] + 1   # one more step than the current square

                # Is this a better way to reach the neighbour than any before?
                if temp_g < g_score.get(neighbor, float('inf')):
                    g_score[neighbor] = temp_g
                    f = temp_g + heuristic(neighbor, goal)   # f = g + h
                    heapq.heappush(open_list, (f, neighbor))
                    came_from[neighbor] = current            # leave a breadcrumb

    return None   # nothing left to explore and the goal was never reached


# ---------------------------------------------------------------------------
# Example usage
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    # Create a 10x10 grid of zeros (all free space).
    grid = [[0] * 10 for _ in range(10)]

    # Add a wall (obstacle) along row 5, from column 3 to column 7.
    for i in range(3, 8):
        grid[5][i] = 1

    # Start and goal positions as (row, col).
    start, goal = (2, 2), (7, 7)

    # Run A*.
    path = astar(grid, start, goal)

    # Draw the result: S = start, G = goal, * = path, [] = wall, . = empty.
    for i in range(10):
        row = ""
        for j in range(10):
            if (i, j) == start:
                row += "S "
            elif (i, j) == goal:
                row += "G "
            elif (i, j) in (path or []):
                row += "* "
            elif grid[i][j] == 1:
                row += "[]"
            else:
                row += ". "
        print(row)

    if path:
        print(f"\nPath length: {len(path)} steps")
