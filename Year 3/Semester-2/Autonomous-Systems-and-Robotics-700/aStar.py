# Method 2: Easy Method
# Using a nested dictionary

graph = {
    'A': {'B': 4, 'C': 2},
    'B': {'A': 4, 'C': 1, 'D': 5},
    'C': {'A': 2, 'B': 1, 'D': 8, 'E': 10},
    'D': {'B': 5, 'C': 8, 'E': 2, 'F': 6},
    'E': {'C': 10, 'D': 2, 'F': 3},
    'F': {'D': 6, 'E': 3}
}

def dijkstra(graph, start):

    # Store the shortest distance from the start node
    # Initially, every node has an infinite distance
    shortest_distance = {node: float('inf') for node in graph}

    # The distance from the start node to itself is 0
    shortest_distance[start] = 0

    # Store nodes that have been visited
    # We use a set because a set does not allow duplicates
    visited = set()

    # Store the previous node used to reach each node
    # This will be used later to build the shortest path
    previous_node = {}

    # The loop will run until all the nodes have been visited
    while len(visited) < len(graph):

        # Find the unvisited node with the smallest distance
        current_node = None

        for node in graph:

            # Only check nodes that have not been visited
            if node not in visited:

                # Select the node with the smallest distance
                if current_node is None or shortest_distance[node] < shortest_distance[current_node]:
                    current_node = node

        # Stop if there is no unvisited node
        if current_node is None:
            break

        # Check all neighbouring nodes connected to the current node
        for neighbor, weight in graph[current_node].items():

            # Calculate the distance through the current node
            distance = shortest_distance[current_node] + weight

            # If this distance is shorter, update it
            if distance < shortest_distance[neighbor]:

                # Store the new shortest distance
                shortest_distance[neighbor] = distance

                # Store the current node as the previous node
                previous_node[neighbor] = current_node

        # Mark the current node as visited
        visited.add(current_node)

    # Return the shortest distances and previous nodes
    return shortest_distance, previous_node

# Calling the method and telling it where to start
# Start Dijkstra's algorithm at Node A
distances, previous = dijkstra(graph, 'A')

# Display the shortest distance from A to every node
print("Shortest distance from A:")

for location in sorted(distances):
    print(f"{location}: {distances[location]}")

def get_path(previous, end):

    # Create an empty list to store the path
    path = []

    # Work backwards from the destination node
    # until reaching the starting node
    while end in previous:

        # Add the current node to the beginning of the path
        path.insert(0, end)

        # Move to the previous node
        end = previous[end]

    # Add the starting node to the path
    path.insert(0, end)

    # Return the path
    return path

# Set the destination node
destination = 'F'

# Find the shortest path from A to F
path = get_path(previous, destination)

# Display the shortest path
print(f"\nShortest path from A to {destination}: {' -> '.join(path)}")