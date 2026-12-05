"""
ASR700  |  Chapter 3: Motion Planning & Pathfinding
File:    ch3_05_astar_multiple_heuristics.py
Topic:   A flexible A* that works on grids AND general graphs, and compares
         three different heuristics (Manhattan, Euclidean, Diagonal).

THE EQUATION
------------
        f(n) = g(n) + h(n)
   g(n) = real cost so far,  h(n) = estimated cost remaining.

THE THREE HEURISTICS, EXPLAINED WITH EVERYDAY PICTURES
------------------------------------------------------
Let dx = difference in rows and dy = difference in columns.

1. MANHATTAN   h = |dx| + |dy|
   A taxi in a city with a street grid. You can only go along the streets.
   Best when movement is limited to up/down/left/right.

2. EUCLIDEAN   h = sqrt(dx^2 + dy^2)
   A bird flying in a straight line. This is Pythagoras' theorem.
   Example: dx = 3, dy = 4  ->  sqrt(9 + 16) = 5.
   Good when movement in any direction (including diagonal) is allowed.

3. DIAGONAL (Chebyshev)   h = max(|dx|, |dy|)
   A king in chess: he moves one square in any of 8 directions per turn, so
   the number of moves is the LARGER of the two gaps.
   Example: dx = 3, dy = 4  ->  4 moves.

IS THE HEURISTIC "SAFE"? (ADMISSIBILITY)
----------------------------------------
A* only guarantees the SHORTEST path if h NEVER overestimates the true
remaining cost. Think of a GPS that says "10 minutes left" when it really
takes 8: that is an overestimate, and the app might choose a worse route.
 * With 4-way movement, Manhattan never overestimates: SAFE.
 * With 8-way movement (diagonals cost sqrt(2)), Manhattan CAN overestimate,
   so it is not guaranteed optimal. Euclidean and Diagonal never overestimate:
   SAFE. This is why compare_heuristics() below may show slightly different
   paths for Manhattan.

DIAGONAL MOVEMENT COSTS
-----------------------
A diagonal step covers more ground than a straight step. It is the hypotenuse
of a 1 x 1 square: sqrt(1^2 + 1^2) = sqrt(2) = about 1.41. So straight steps
cost 1 and diagonal steps cost 1.41.

Run it with:   python ch3_05_astar_multiple_heuristics.py
"""

import heapq
import math
from typing import List, Tuple, Dict, Set, Optional, Callable


class Node:
    """One square (or graph node) that A* has discovered."""

    def __init__(self, position: Tuple[int, int], g_cost: float = 0,
                 h_cost: float = 0, parent=None):
        self.position = position
        self.g_cost = g_cost                 # cost from the start
        self.h_cost = h_cost                 # heuristic estimate to the goal
        self.f_cost = g_cost + h_cost        # total estimated cost
        self.parent = parent                 # where we came from (for the path)

    # heapq uses "<" to decide order. We want the LOWEST f_cost first.
    def __lt__(self, other):
        return self.f_cost < other.f_cost

    # Two nodes are "the same" if they sit at the same position.
    def __eq__(self, other):
        return self.position == other.position

    def __hash__(self):
        return hash(self.position)


# ----- The three heuristic functions -----------------------------------------
def manhattan_distance(pos1: Tuple[int, int], pos2: Tuple[int, int]) -> float:
    """Manhattan distance heuristic (for grid-based movement)."""
    return abs(pos1[0] - pos2[0]) + abs(pos1[1] - pos2[1])


def euclidean_distance(pos1: Tuple[int, int], pos2: Tuple[int, int]) -> float:
    """Euclidean (straight line) distance heuristic."""
    return math.sqrt((pos1[0] - pos2[0]) ** 2 + (pos1[1] - pos2[1]) ** 2)


def diagonal_distance(pos1: Tuple[int, int], pos2: Tuple[int, int]) -> float:
    """Diagonal distance heuristic (Chebyshev distance)."""
    dx = abs(pos1[0] - pos2[0])
    dy = abs(pos1[1] - pos2[1])
    return max(dx, dy)


# ----- A* on a grid ----------------------------------------------------------
def astar_grid(grid: List[List[int]], start: Tuple[int, int], goal: Tuple[int, int],
               heuristic: Callable = manhattan_distance,
               allow_diagonal: bool = False) -> Optional[List[Tuple[int, int]]]:
    """
    A* pathfinding on a 2D grid.

    Args:
        grid:           2D list where 0 = walkable, 1 = obstacle
        start:          starting position (row, col)
        goal:           goal position (row, col)
        heuristic:      which heuristic function to use
        allow_diagonal: whether diagonal movement is allowed

    Returns:
        List of positions representing the path, or None if no path exists.
    """
    rows, cols = len(grid), len(grid[0])

    # Safety check: start and goal must be inside the grid and not on a wall.
    if (start[0] < 0 or start[0] >= rows or start[1] < 0 or start[1] >= cols or
            goal[0] < 0 or goal[0] >= rows or goal[1] < 0 or goal[1] >= cols or
            grid[start[0]][start[1]] == 1 or grid[goal[0]][goal[1]] == 1):
        return None

    # Decide which moves are allowed and what each one costs.
    if allow_diagonal:
        # 8-directional movement.
        movements = [(-1, -1), (-1, 0), (-1, 1), (0, -1), (0, 1), (1, -1), (1, 0), (1, 1)]
        # Diagonal steps cost sqrt(2); straight steps cost 1.
        # (The costs line up with the movements list above, in the same order.)
        costs = [math.sqrt(2), 1, math.sqrt(2), 1, 1, math.sqrt(2), 1, math.sqrt(2)]
    else:
        # 4-directional movement: up, down, left, right.
        movements = [(-1, 0), (1, 0), (0, -1), (0, 1)]
        costs = [1, 1, 1, 1]

    # Create the starting node.
    start_node = Node(start, 0, heuristic(start, goal))

    # open_list = squares waiting to be explored (a priority queue by f_cost).
    # closed_set = squares we are completely finished with.
    open_list = [start_node]
    closed_set: Set[Tuple[int, int]] = set()

    # open_dict lets us quickly look up a node that is already waiting.
    open_dict: Dict[Tuple[int, int], Node] = {start: start_node}

    while open_list:
        # Take the node with the lowest f_cost.
        current_node = heapq.heappop(open_list)
        current_pos = current_node.position

        # It is no longer "waiting"; it is now being processed.
        if current_pos in open_dict:
            del open_dict[current_pos]

        closed_set.add(current_pos)

        # Reached the goal: rebuild the path by following the parent links.
        if current_pos == goal:
            path = []
            while current_node:
                path.append(current_node.position)
                current_node = current_node.parent
            return path[::-1]   # reverse to get start-to-goal order

        # Explore each allowed neighbour.
        for i, (dr, dc) in enumerate(movements):
            neighbor_pos = (current_pos[0] + dr, current_pos[1] + dc)

            # Must be inside the grid, not a wall, and not already finished.
            if (0 <= neighbor_pos[0] < rows and 0 <= neighbor_pos[1] < cols and
                    grid[neighbor_pos[0]][neighbor_pos[1]] == 0 and
                    neighbor_pos not in closed_set):

                # g for the neighbour = our g + the cost of this particular move.
                tentative_g_cost = current_node.g_cost + costs[i]
                h_cost = heuristic(neighbor_pos, goal)

                if neighbor_pos in open_dict:
                    # We already knew about this square. Is the new route better?
                    neighbor_node = open_dict[neighbor_pos]
                    if tentative_g_cost < neighbor_node.g_cost:
                        neighbor_node.g_cost = tentative_g_cost
                        neighbor_node.f_cost = tentative_g_cost + h_cost
                        neighbor_node.parent = current_node
                        # We changed a cost, so ask the heap to reorganise itself.
                        heapq.heapify(open_list)
                else:
                    # Brand new square: create it and add it to the waiting list.
                    neighbor_node = Node(neighbor_pos, tentative_g_cost, h_cost, current_node)
                    heapq.heappush(open_list, neighbor_node)
                    open_dict[neighbor_pos] = neighbor_node

    return None   # no path found


# ----- A* on a general graph (not a grid) ------------------------------------
def astar_graph(graph: Dict, start, goal, heuristic: Callable) -> Optional[List]:
    """
    A* for general graphs (like a road map).

    Args:
        graph:     {node: [(neighbour, cost), ...]}
        start:     start node
        goal:      goal node
        heuristic: function taking (node, goal) and returning the estimated cost

    Returns:
        List representing the path, or None if no path exists.
    """
    start_node = Node(start, 0, heuristic(start, goal))

    open_list = [start_node]
    closed_set = set()
    open_dict = {start: start_node}

    while open_list:
        current_node = heapq.heappop(open_list)
        current_pos = current_node.position

        if current_pos in open_dict:
            del open_dict[current_pos]

        closed_set.add(current_pos)

        if current_pos == goal:
            path = []
            while current_node:
                path.append(current_node.position)
                current_node = current_node.parent
            return path[::-1]

        # Explore neighbours. Here each neighbour comes with its own road cost.
        if current_pos in graph:
            for neighbor, cost in graph[current_pos]:
                if neighbor not in closed_set:
                    tentative_g_cost = current_node.g_cost + cost
                    h_cost = heuristic(neighbor, goal)

                    if neighbor in open_dict:
                        neighbor_node = open_dict[neighbor]
                        if tentative_g_cost < neighbor_node.g_cost:
                            neighbor_node.g_cost = tentative_g_cost
                            neighbor_node.f_cost = tentative_g_cost + h_cost
                            neighbor_node.parent = current_node
                            heapq.heapify(open_list)
                    else:
                        neighbor_node = Node(neighbor, tentative_g_cost, h_cost, current_node)
                        heapq.heappush(open_list, neighbor_node)
                        open_dict[neighbor] = neighbor_node

    return None


def print_grid_with_path(grid: List[List[int]], path: List[Tuple[int, int]] = None):
    """Visualise the grid with the path drawn on it."""
    if not path:
        path = []

    path_set = set(path)

    for i, row in enumerate(grid):
        line = ""
        for j, cell in enumerate(row):
            if (i, j) in path_set:
                if (i, j) == path[0]:        # Start
                    line += "S "
                elif (i, j) == path[-1]:     # Goal
                    line += "G "
                else:
                    line += "* "
            elif cell == 1:
                line += "[]"                 # Obstacle
            else:
                line += ". "                 # Empty space
        print(line)


def compare_heuristics():
    """Run A* with each heuristic on the same map and compare the results."""
    grid = [
        [0, 0, 0, 1, 0, 0, 0],
        [0, 1, 0, 1, 0, 1, 0],
        [0, 1, 0, 0, 0, 1, 0],
        [0, 0, 0, 1, 1, 1, 0],
        [1, 1, 0, 0, 0, 0, 0],
        [0, 0, 0, 1, 1, 1, 1],
        [0, 0, 0, 0, 0, 0, 0]
    ]

    start = (0, 0)
    goal = (6, 6)

    heuristics = [
        ("Manhattan", manhattan_distance),
        ("Euclidean", euclidean_distance),
        ("Diagonal", diagonal_distance)
    ]

    print("Heuristic Comparison")
    print("=" * 50)
    print("Grid:")
    print_grid_with_path(grid)
    print()

    for name, heuristic_func in heuristics:
        path = astar_grid(grid, start, goal, heuristic_func, allow_diagonal=True)
        if path:
            print(f"{name} Heuristic:")
            print(f"  Path length (squares): {len(path)}")
            # Add up the REAL cost of each step: straight = 1, diagonal = 1.41.
            # We use Euclidean distance between consecutive squares to measure it.
            total_cost = sum(euclidean_distance(path[i], path[i + 1])
                             for i in range(len(path) - 1))
            print(f"  Path cost: {total_cost:.2f}")
            print_grid_with_path(grid, path)
            print()


# ---------------------------------------------------------------------------
# Example usage and demonstrations
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    print("A* Algorithm Demonstration")
    print("=" * 40)

    # Example 1: simple grid pathfinding.
    simple_grid = [
        [0, 0, 1, 0, 0],
        [0, 0, 1, 0, 0],
        [0, 0, 0, 0, 0],
        [0, 1, 1, 1, 0],
        [0, 0, 0, 0, 0]
    ]

    start_pos = (0, 0)
    goal_pos = (4, 4)

    print("Example 1: Grid Pathfinding")
    print("Original grid:")
    print_grid_with_path(simple_grid)

    path = astar_grid(simple_grid, start_pos, goal_pos, manhattan_distance)

    if path:
        print(f"\nPath found with {len(path)} steps:")
        print_grid_with_path(simple_grid, path)
        print(f"Path: {' -> '.join([str(p) for p in path])}")
    else:
        print("No path found!")

    print("\n" + "=" * 40)

    # Example 2: graph pathfinding (a tiny road map with named towns).
    graph = {
        'A': [('B', 1), ('C', 4)],
        'B': [('A', 1), ('C', 2), ('D', 5)],
        'C': [('A', 4), ('B', 2), ('D', 1)],
        'D': [('B', 5), ('C', 1), ('E', 3)],
        'E': [('D', 3)]
    }

    def simple_heuristic(node, goal):
        """
        A hand-written heuristic for this tiny example: our estimate of how far
        each town is from 'E'. These guesses never exceed the real distance, so
        the heuristic is safe (admissible).
        """
        distances = {'A': 4, 'B': 3, 'C': 2, 'D': 1, 'E': 0}
        return distances.get(node, 0)

    print("Example 2: Graph Pathfinding")
    graph_path = astar_graph(graph, 'A', 'E', simple_heuristic)

    if graph_path:
        print(f"Path from A to E: {' -> '.join(graph_path)}")
    else:
        print("No path found!")

    print("\n" + "=" * 40)
    compare_heuristics()
