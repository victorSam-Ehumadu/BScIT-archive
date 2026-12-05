"""
ASR700  |  Chapter 3: Motion Planning & Pathfinding
File:    ch3_02_dijkstra_optimized.py
Topic:   Faster versions of Dijkstra's algorithm.

WHY DO WE NEED A FASTER VERSION?
--------------------------------
In the basic version (ch3_01) the line
        current = min(unvisited, key=...)
scans EVERY unvisited node each time to find the closest one. On a map with
10,000 intersections that is a lot of repeated searching, like re-reading the
whole phone book every time you need the next name.

THE FIX: A PRIORITY QUEUE (a "min-heap")
----------------------------------------
Python's `heapq` keeps a list organised so that the SMALLEST item is always
instantly available at the front. Think of a hospital emergency room: the
patient with the highest priority is always seen next, without anyone having
to re-sort the whole waiting room.

This file contains four versions from the study guide:

 1. dijkstra_optimized            heap-based, finds the best route to ALL nodes
 2. dijkstra_single_target        stops as soon as the target is reached
 3. dijkstra_with_node_objects    same idea using small Node objects
 4. dijkstra_bidirectional        searches from BOTH ends and meets in the middle

IMPORTANT NOTE ABOUT VERSION 4
------------------------------
In the study guide, the bidirectional example printed a distance of "inf" for
A -> F. That is NOT because there are "infinite ways" to get there. It was a
bug: the guide's "have the two searches met?" test looked in a dictionary that
contains EVERY node (initially set to infinity), so the test was always true
and the search stopped straight away, before any path had been found.
The version below fixes this by:
   * only counting a meeting when a node has a REAL (finite) distance from
     BOTH directions, and
   * stopping only when no better route could possibly still exist.

Run it with:   python ch3_02_dijkstra_optimized.py
"""

import heapq                      # the min-heap (priority queue)
from collections import defaultdict
import time                       # to measure how long each version takes


# ---------------------------------------------------------------------------
# VERSION 1: heap-based Dijkstra (finds shortest paths to every node)
# ---------------------------------------------------------------------------
def dijkstra_optimized(graph, start):
    """
    Dijkstra using a min-heap priority queue.

    Args:
        graph: {node: {neighbour: weight}} adjacency dictionary
        start: starting node

    Returns:
        distances: shortest distance to each node
        previous:  breadcrumb trail used to rebuild paths
    """

    # Same set-up as the basic version: infinity everywhere, 0 at the start.
    distances = {node: float('inf') for node in graph}
    distances[start] = 0
    previous = {node: None for node in graph}

    # The priority queue holds (distance, node) pairs. heapq always pops the
    # pair with the SMALLEST distance first. We begin with only the start.
    pq = [(0, start)]

    # Nodes that are finished. Needed because the same node can be pushed into
    # the heap more than once (each time we find a shorter route to it).
    visited = set()

    while pq:
        # Pull out the closest unfinished node. This is fast: O(log n).
        current_distance, current_node = heapq.heappop(pq)

        # If we already finished this node, this is an old, longer entry. Skip.
        if current_node in visited:
            continue

        visited.add(current_node)

        # Check every road leaving this node.
        for neighbor, weight in graph[current_node].items():
            if neighbor not in visited:
                # Cost to reach the neighbour by going through current_node.
                new_distance = current_distance + weight

                # Better than what we knew? Update and queue it for later.
                if new_distance < distances[neighbor]:
                    distances[neighbor] = new_distance
                    previous[neighbor] = current_node
                    heapq.heappush(pq, (new_distance, neighbor))

    return distances, previous


# ---------------------------------------------------------------------------
# VERSION 2: stop early when the target is reached
# ---------------------------------------------------------------------------
def dijkstra_single_target(graph, start, target):
    """
    Same as above, but quits as soon as the target is the closest node left.

    Real-world meaning: if you only want to know how to get to the airport,
    there is no point working out the best route to every suburb as well.
    """
    distances = {node: float('inf') for node in graph}
    distances[start] = 0
    previous = {node: None for node in graph}

    pq = [(0, start)]
    visited = set()

    while pq:
        current_distance, current_node = heapq.heappop(pq)

        # EARLY TERMINATION: the first time the target comes off the heap its
        # distance is guaranteed to be the best possible, so we can stop.
        if current_node == target:
            break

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


# ---------------------------------------------------------------------------
# VERSION 3: using small Node objects instead of (distance, name) tuples
# ---------------------------------------------------------------------------
def dijkstra_with_node_objects(graph, start):
    """
    Same algorithm, but every node is a little object that carries its own
    distance, its previous node and a visited flag. This style is handy when
    nodes need to store extra information (like a robot's battery level).
    """

    class Node:
        def __init__(self, name, distance=float('inf')):
            self.name = name
            self.distance = distance
            self.previous = None
            self.visited = False

        # heapq needs to know how to compare two Nodes. "Smaller" means
        # "has the smaller distance", so the closest Node pops first.
        def __lt__(self, other):
            return self.distance < other.distance

    # Create one Node object per name in the graph.
    nodes = {name: Node(name) for name in graph}
    nodes[start].distance = 0

    # The heap now holds Node objects directly.
    pq = [nodes[start]]
    heapq.heapify(pq)

    while pq:
        current = heapq.heappop(pq)

        if current.visited:
            continue

        current.visited = True

        for neighbor_name, weight in graph[current.name].items():
            neighbor = nodes[neighbor_name]

            if not neighbor.visited:
                new_distance = current.distance + weight

                if new_distance < neighbor.distance:
                    neighbor.distance = new_distance
                    neighbor.previous = current
                    heapq.heappush(pq, neighbor)

    # Convert back to plain dictionaries so every version returns the same shape.
    distances = {name: node.distance for name, node in nodes.items()}
    previous = {name: node.previous.name if node.previous else None
                for name, node in nodes.items()}

    return distances, previous


# ---------------------------------------------------------------------------
# VERSION 4: bidirectional Dijkstra (two searches that meet in the middle)
# ---------------------------------------------------------------------------
def dijkstra_bidirectional(graph, start, target):
    """
    Search forward from the start AND backward from the target at the same
    time, until the two searches meet.

    Real-world picture: two friends looking for each other in a big mall.
    Each searches outward from where they stand. Two small circles of search
    cover far less ground than one huge circle, so they find each other faster.

    Returns:
        (total_distance, path)  or  (inf, []) if no route exists.
    """

    # The backward search walks roads in reverse, so we build a reversed graph:
    # for every road u->v with cost w we add v->u with cost w.
    reverse_graph = defaultdict(dict)
    for node in graph:
        for neighbor, weight in graph[node].items():
            reverse_graph[neighbor][node] = weight

    # Forward search state (from the start).
    dist_f = {node: float('inf') for node in graph}
    dist_f[start] = 0
    prev_f = {node: None for node in graph}
    pq_f = [(0, start)]
    visited_f = set()

    # Backward search state (from the target).
    dist_b = {node: float('inf') for node in graph}
    dist_b[target] = 0
    prev_b = {node: None for node in graph}   # prev_b[x] = next node towards the target
    pq_b = [(0, target)]
    visited_b = set()

    best_total = float('inf')   # best full route found so far
    meeting_point = None        # the node where the two halves join

    # Special case: start and target are the same place.
    if start == target:
        return 0, [start]

    def step(adj, dist, prev, pq, visited, other_dist):
        """Process ONE node from one search direction."""
        nonlocal best_total, meeting_point

        current_distance, node = heapq.heappop(pq)
        if node in visited:          # stale heap entry, skip it
            return
        visited.add(node)

        for neighbor, weight in adj[node].items():
            new_distance = current_distance + weight
            if new_distance < dist[neighbor]:
                dist[neighbor] = new_distance
                prev[neighbor] = node
                heapq.heappush(pq, (new_distance, neighbor))

            # Have the two searches touched? Only if the OTHER side has a real
            # (finite) distance to this neighbour. This is the check the
            # study guide version got wrong.
            if other_dist[neighbor] != float('inf'):
                total = dist[neighbor] + other_dist[neighbor]
                if total < best_total:
                    best_total = total
                    meeting_point = neighbor

    # Alternate: one forward step, one backward step, repeat.
    while pq_f and pq_b:
        # STOP RULE: if the cheapest unexplored forward node plus the cheapest
        # unexplored backward node already costs at least as much as our best
        # route, no shorter route can still be hiding. We are done.
        if pq_f[0][0] + pq_b[0][0] >= best_total:
            break

        step(graph, dist_f, prev_f, pq_f, visited_f, dist_b)
        if pq_b:
            step(reverse_graph, dist_b, prev_b, pq_b, visited_b, dist_f)

    if meeting_point is None:
        return float('inf'), []     # the two searches never met: no route

    # Rebuild the route in two halves and stitch them together.
    # Half 1: start -> meeting point (follow prev_f backwards, then flip).
    forward_path = []
    current = meeting_point
    while current is not None:
        forward_path.append(current)
        current = prev_f[current]
    forward_path.reverse()

    # Half 2: meeting point -> target (prev_b already points towards target).
    backward_path = []
    current = prev_b[meeting_point]
    while current is not None:
        backward_path.append(current)
        current = prev_b[current]

    return best_total, forward_path + backward_path


def get_shortest_path(previous, start, end):
    """Rebuild a route by following 'previous' breadcrumbs backwards."""
    path = []
    current = end

    while current is not None:
        path.append(current)
        current = previous[current]

    path.reverse()
    return path if path[0] == start else []


# ---------------------------------------------------------------------------
# BENCHMARK: how much faster are the optimised versions?
# ---------------------------------------------------------------------------
def create_large_graph(size):
    """
    Build a size x size grid of nodes named "row,col". Each node connects to
    its up/down/left/right neighbours with a cost of 1 (like city blocks).
    """
    graph = defaultdict(dict)
    for i in range(size):
        for j in range(size):
            node = f"{i},{j}"
            if i > 0:
                graph[node][f"{i - 1},{j}"] = 1
            if j > 0:
                graph[node][f"{i},{j - 1}"] = 1
            if i < size - 1:
                graph[node][f"{i + 1},{j}"] = 1
            if j < size - 1:
                graph[node][f"{i},{j + 1}"] = 1
    return dict(graph)


def benchmark_implementations():
    """
    Time the different versions on grids of growing size.

    Note: timings depend on your computer and on the SHAPE of the map. On this
    open grid, going corner to corner, the single-target version only saves a
    little, and bidirectional search can even be slower because of its extra
    bookkeeping. Always measure on your own kind of map before choosing.
    """
    print("Performance Comparison")
    print("=" * 50)

    for size in [20, 50, 100]:
        print(f"\nTesting {size}x{size} grid ({size * size} nodes):")

        graph = create_large_graph(size)
        start_node = "0,0"
        target_node = f"{size - 1},{size - 1}"   # opposite corner

        # Time 1: standard heap version (explores everything).
        start_time = time.time()
        distances, previous = dijkstra_optimized(graph, start_node)
        opt_time = time.time() - start_time

        # Time 2: single target version (stops early).
        start_time = time.time()
        distances_single, previous_single = dijkstra_single_target(graph, start_node, target_node)
        single_time = time.time() - start_time

        # Time 3: bidirectional version.
        start_time = time.time()
        bi_distance, bi_path = dijkstra_bidirectional(graph, start_node, target_node)
        bi_time = time.time() - start_time

        print(f"  Standard optimized:    {opt_time:.4f}s")
        print(f"  Single target:         {single_time:.4f}s")
        print(f"  Bidirectional:         {bi_time:.4f}s")
        # max(..., 1e-9) avoids a divide-by-zero on very fast runs.
        print(f"  Single target speedup: {opt_time / max(single_time, 1e-9):.2f}x")
        print(f"  Bidirectional speedup: {opt_time / max(bi_time, 1e-9):.2f}x")


# ---------------------------------------------------------------------------
# Example usage
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    graph = {
        'A': {'B': 4, 'C': 2},
        'B': {'A': 4, 'C': 1, 'D': 5},
        'C': {'A': 2, 'B': 1, 'D': 8, 'E': 10},
        'D': {'B': 5, 'C': 8, 'E': 2, 'F': 6},
        'E': {'C': 10, 'D': 2, 'F': 3},
        'F': {'D': 6, 'E': 3}
    }

    print("Optimized Dijkstra's Algorithm Demo")
    print("=" * 40)

    # Standard heap version.
    distances, previous = dijkstra_optimized(graph, 'A')

    print("Shortest distances from A:")
    for node in sorted(distances.keys()):
        print(f"  A -> {node}: {distances[node]}")

    print("\nShortest paths:")
    for node in sorted(graph.keys()):
        if node != 'A':
            path = get_shortest_path(previous, 'A', node)
            print(f"  A to {node}: {' -> '.join(path)} (distance: {distances[node]})")

    # Node-object version should give identical answers.
    d_obj, _ = dijkstra_with_node_objects(graph, 'A')
    print("\nNode-object version matches standard version:", d_obj == distances)

    # Single target example.
    print("\n" + "=" * 40)
    print("Single target optimization (A to F):")
    distances_single, previous_single = dijkstra_single_target(graph, 'A', 'F')
    path_to_f = get_shortest_path(previous_single, 'A', 'F')
    print(f"Path: {' -> '.join(path_to_f)}")
    print(f"Distance: {distances_single['F']}")

    # Bidirectional example (fixed: now returns a real distance, not 'inf').
    print("\n" + "=" * 40)
    print("Bidirectional search (A to F):")
    bi_distance, bi_path = dijkstra_bidirectional(graph, 'A', 'F')
    print(f"Path: {' -> '.join(bi_path)}")
    print(f"Distance: {bi_distance}")

    # Performance benchmark.
    print("\n" + "=" * 40)
    benchmark_implementations()
