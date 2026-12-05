import heapq

def dijkstra_optimized(graph, start):

    distances = {node: float('inf') for node in graph}
    distances[start] = 0
    previous = {node: None for node in graph}

    pq = [(0, start)]

    visited = set()

    while pq:

        current_distance, current_node = heapq.heappop(pq)

        if current_node in visited:
            continue

        visited.add(current_node)

        for neighbor, weight in graph[current_node].items():

            if neighbor not in visited:
                new_distance = current_distance + weight

                if new_distance < distances[neighbor]:
                    distances[neighbor] = new_distance
                    previous[neighbor] = current_node
                    heapq.heappush(pq, (new_distance, neighbor))

    return distances, previous

def get_shortest_path(previous, start, end):
    
    path = []
    current = end

    while current is not None:
        path.append(current)
        current = previous[current]

    path.reverse()
    return path if path[0] == start else []

graph = {
    'A': {'B': 4, 'C': 2},
    'B': {'A': 4, 'C': 1, 'D': 5},
    'C': {'A': 2, 'B': 1, 'D': 8, 'E': 10},
    'D': {'B': 5, 'C': 8, 'E': 2, 'F': 6},
    'E': {'C': 10, 'D': 2, 'F': 3},
    'F': {'D': 6, 'E': 3}
}

distances, previous = dijkstra_optimized(graph, 'A')

print("Distance:", distances)
print("Previous:", previous)

print("Shortest distances from A:")
for node in sorted(distances.keys()):
    print(f"  A -> {node}: {distances[node]}")


print("\nShortest paths:")
for node in sorted(graph.keys()):
    if node != 'A':
        path = get_shortest_path(previous, 'A', node)
        print(f"  A to {node}: {' -> '.join(path)} (distance: {distances[node]})")