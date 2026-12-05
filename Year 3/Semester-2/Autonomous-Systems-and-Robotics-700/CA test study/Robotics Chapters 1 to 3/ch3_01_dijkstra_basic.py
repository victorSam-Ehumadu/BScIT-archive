"""
ASR700  |  Chapter 3: Motion Planning & Pathfinding
File:    ch3_01_dijkstra_basic.py
Topic:   Dijkstra's algorithm, the basic (easy to read) version.

THE BIG IDEA (a real-world picture)
-----------------------------------
Think of Google Maps or Waze. Every intersection is a NODE, every road between
two intersections is an EDGE, and the time or distance of that road is its
WEIGHT (the "cost"). Dijkstra answers: "What is the cheapest way to get from
my starting point to EVERY other place on the map?"

HOW IT THINKS (the 4 steps from the study guide)
------------------------------------------------
1. Initialise: the start is 0 away from itself; everywhere else is "infinity"
   (we have not found a way there yet).
2. Put every node in an "unvisited" pile.
3. Repeatedly:
     a. Pick the unvisited node with the smallest known distance.
     b. Look at each of its neighbours and work out the distance
        "if I go through the current node".
     c. If that is shorter than what we knew, update it (and remember
        which node we came from).
     d. Mark the current node as visited (we now know its best distance).
4. Walk backwards through the "previous" notes to rebuild the path.

THE KEY EQUATION (in plain words)
---------------------------------
    new_distance = distance_to_current + weight_of_road_to_neighbour
    if new_distance < best_known_distance_to_neighbour:  update it

Example: you live at A. The direct road A to C costs 2 min. Going A to B costs
4 and B to C costs 1, so via B costs 5. Since 2 < 5, the direct road wins.

RULE: Dijkstra only works when no road has a NEGATIVE cost (you cannot
"gain" time by driving a road), which is true for distance and time.

Run it with:   python ch3_01_dijkstra_basic.py
"""


def dijkstra(graph, start):
    """
    Basic implementation of Dijkstra's algorithm.

    Args:
        graph: Dictionary where each key is a node and each value is another
               dictionary of {neighbour: weight}.
               Example: {'A': {'B': 1, 'C': 4}, 'B': {'A': 1, 'C': 2}, ...}
        start: The node we start from.

    Returns:
        distances: shortest known distance from start to every node
        previous:  for each node, the node we came from on the best route
                   (this lets us rebuild the whole path later)
    """

    # Step 1: every node starts at "infinity" (unreachable so far) ...
    distances = {node: float('inf') for node in graph}
    # ... except the start, which is 0 steps away from itself.
    distances[start] = 0

    # "previous" is our breadcrumb trail. previous['D'] = 'B' means:
    # "the best way to reach D is by coming from B".
    previous = {node: None for node in graph}

    # Step 2: nodes we have not finished with yet.
    unvisited = set(graph.keys())

    # Step 3: keep going until every node has been processed.
    while unvisited:
        # 3a. Choose the unvisited node that is currently closest to the start.
        #     min(...) with key= means "smallest according to distances[node]".
        current = min(unvisited, key=lambda node: distances[node])

        # If even the closest remaining node is still at infinity, the rest of
        # the graph cannot be reached from the start (e.g. a closed-off road).
        if distances[current] == float('inf'):
            break

        # 3d. We now treat this node as finished (its distance is final).
        unvisited.remove(current)

        # 3b. Look at every road leaving the current node.
        for neighbor, weight in graph[current].items():
            # Only bother with neighbours we have not finished yet.
            if neighbor in unvisited:
                # Distance if we travel through 'current' to reach 'neighbor'.
                new_distance = distances[current] + weight

                # 3c. Found a shorter way? Then update the record and breadcrumb.
                if new_distance < distances[neighbor]:
                    distances[neighbor] = new_distance
                    previous[neighbor] = current

    # NOTE: return sits OUTSIDE the while loop. We only hand back results once
    # every reachable node has been processed.
    return distances, previous


def get_shortest_path(previous, start, end):
    """
    Rebuild the route from start to end by following the breadcrumbs backwards.
    """
    path = []
    current = end

    # Walk backwards: end -> its previous -> its previous ... until we hit None
    # (None is the "previous" of the start node).
    while current is not None:
        path.append(current)
        current = previous[current]

    # We built the list end-to-start, so flip it to read start-to-end.
    path.reverse()

    # If the first node is not our start, the end was unreachable: return [].
    return path if path[0] == start else []


# ---------------------------------------------------------------------------
# Example usage. This block only runs when you run THIS file directly.
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    # A small map as an "adjacency list": each town and the roads out of it.
    # 'A': {'B': 4, 'C': 2} means A->B costs 4 and A->C costs 2.
    graph = {
        'A': {'B': 4, 'C': 2},
        'B': {'A': 4, 'C': 1, 'D': 5},
        'C': {'A': 2, 'B': 1, 'D': 8, 'E': 10},
        'D': {'B': 5, 'C': 8, 'E': 2, 'F': 6},
        'E': {'C': 10, 'D': 2, 'F': 3},
        'F': {'D': 6, 'E': 3}
    }

    # Run Dijkstra's algorithm from node 'A'.
    distances, previous = dijkstra(graph, 'A')

    print("Shortest distances from A:")
    for node in sorted(distances.keys()):
        print(f"A -> {node}: {distances[node]}")

    print("\nShortest paths from A:")
    for node in sorted(graph.keys()):
        if node != 'A':
            path = get_shortest_path(previous, 'A', node)
            path_str = ' -> '.join(path)
            print(f"A to {node}: {path_str} (distance: {distances[node]})")
