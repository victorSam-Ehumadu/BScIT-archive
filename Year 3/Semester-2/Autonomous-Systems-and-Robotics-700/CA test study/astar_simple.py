import heapq

def heuristic(pos1, pos2):
    # Manhattan distance
    return abs(pos1[0] - pos2[0]) + abs(pos1[1] - pos2[1])

def get_neighbors(grid, pos):
    # positions are made up of rows and columns
    row, col = pos
    # store neighbors in a list
    neighbors = []

    for dr, dc in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
        new_row, new_col = row + dr, col + dc
        if (0 <= new_row < len(grid)) and (0 <= new_col < len(grid[0])) and grid[new_row][new_col] == 0:
            neighbors.append((new_row, new_col))
    return neighbors

def astar(grid, start, goal):

    open_list = [(0, 0, start, [start])]

    visited = {}

    while open_list:

        f_cost, g_cost, current_pos, path = heapq.heappop(open_list)

        if current_pos in visited and visited[current_pos] <= g_cost:
            continue

        visited[current_pos] = g_cost

        if current_pos == goal:
            return path

        for neighbor in get_neighbors(grid, current_pos):
            new_g_cost = g_cost + 1
            if neighbor in visited and visited[neighbor] <= new_g_cost:
                continue

            h_cost = heuristic(neighbor, goal)

            new_f_cost = new_g_cost + h_cost

            new_path = path + [neighbor]

            heapq.heappush(open_list, (new_f_cost, new_g_cost, neighbor, new_path))
    
    return None

dc_floor = [
    [0, 0, 0, 1, 0],
    [0, 1, 0, 1, 0],
    [0, 1, 0, 0, 0],
    [0, 0, 0, 1, 0],
    [1, 1, 0, 0, 0]
]

start_pos = (0, 0)
goal_pos = (4, 4)

path = astar(dc_floor, start_pos, goal_pos)

if path:
    print("Found Path:")
    print(" -> ".join(str(step) for step in path))
    print(f"Total steps: {len(path) - 1}")
else:
    print("No valid path exists.")