"""
A heapq (priority queue) is a data structure that always give you the smallest (or largest) item quickly without needing to sort the whole list.
"""

import heapq

def astar(grid, start, goal):

    """
        Simple A* pathfinding algorithm for 2D grids
        :param grid: 2D List where 0 = walkable, 1 = obstacle
        :param start: starting position as (row, col)
        :param goal: goal position as (row, col)
        :return List of (row, col) positions from start to goal, or None if no path

        why nested functions and not OOP
    """

    """
        why do this instead of defining them separately?

        1. They share scope with the outer function. get_neighbours uses grid directly without it being passed in as the parameter. It "sees" grid 
        because it is defined inside AStar, where grid already exists. This is called closure. inner functions remembers the variables from 
        where it was created.
        
        2. Namespace cleaniness. heuristic and get_neighbors are only useful inside astar, they don't make sense as standalone tools elsewhere in
        your program. Nesting them keeps them out of the global namespace, so they don't clutter or risk colliding with some other function named
        heuristic elsewhere in your code,
        
        3. Encapsulation: It signals intent. "these are implementation details of astar, not the public interface." Someone reading your module's top-level
        functions only sees astar and print_grid_with_path and the helpers are hidden away from internals.

        trade-off: nested 

    """

    def heuristic(pos1, pos2):
        # Estimates distance between two points  between two point by only moving up/down/left/right
        # (no diagonals) - this is called Manhattan distance
        return abs(pos1[0] - pos2[0]) + abs(pos1[1] - pos2[1])


    def get_neighbors(pos):
        row, col = pos
        neighbors = []
        # Check up, down, left, right (not diagnals)

        for dr, dc in [(-1, 0), (1, 0), (1, 0), (0, -1), (0, 1)]:
            new_row, new_col = row + dr, col + dc
            # Make sure the new position is inside the grid AND not an obstacle
            if (0 <= new_row < len(grid) and 
                0 <= new_col < len(grid[0])
                grid[new_row][new_col] == 0:
                neighbors.append((new_row, new_col))
                )
        return neighbors

    # open_list holds squares we still need to explore.
    # Each entry: (f_cost, g_cost, position, path_so_far)
    # f_cost = g_cost + heuristic, used to decide which square to explore next

    open_list = [(0, 0, start, [start])]

    # visited keeps track of the cheapest cost we've found to reach each square
    visited = {}

    while open_list:
        # Pop the square with the lowest f_cost (most "promising" sqare)
        f_cost, g_cost, current_pos, path = heapq.heapq.heappop(open_list)

        # If you have already reached this 
        if current_pos in visited and visited[current_pos] <= g_cost:
            continue

        visited[current_pos] = g_cost

        if current_pos 
        





