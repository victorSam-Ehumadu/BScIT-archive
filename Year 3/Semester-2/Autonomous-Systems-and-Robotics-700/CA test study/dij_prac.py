def dijkstra(graph, start):

    distances = {node: float('inf') for node in graph}
    distances[start] = 0
    previous = {node: None for node in graph}
    unvisited = set(graph.keys())

    while unvisited:
        current = min(unvisited, key=lambda node: distances[node])

        if distances[current] == float('inf'):
            break

        unvisited.remove(current)

        for neighbor, weight in graph[current].items():
            if neighbor in unvisited:
                new_distance = distances[current] + weight

                if new_distance < distances[neighbor]:
                    distances[neighbor] = new_distance
                    previous[neighbor] = current

    return distances, previous

depots = {
    'Umhlanga': {'Gateway': 3, 'LaLucia': 2},
    'Gateway': {'Umhlanga': 3, 'LaLucia': 4, 'Durban': 9},
    'LaLucia': {'Umhlanga': 2, 'Gateway': 4, 'Phoenix': 7},
    'Durban': {'Gateway': 9, 'Phoenix': 6, 'Verulam': 12},
    'Phoenix': {'LaLucia': 7, 'Durban': 6, 'Verulam': 5},
    'Verulam': {'Durban': 12, 'Phoenix': 5}
}

# Run Dijkstra's algorithm from node 'A'.
distances, previous = dijkstra(depots, 'Umhlanga')

print("Distances:", distances)
print("Previous:", previous)