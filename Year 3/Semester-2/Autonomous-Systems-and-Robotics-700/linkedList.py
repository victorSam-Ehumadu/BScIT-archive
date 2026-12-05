class Node:
    def __init__(self, vertex, weight):
        self.vertex = vertex # the point in the graph. destination vertex
        self.weight = weight # Weight of the edge
        self.next = None # Pointer to the next node

# adjacency list is a collection of multiple list
class Graph:
    def __init__(self, vertices):
        self.vertices = vertices

        # each vertex has a linked list of adjacent
        self.adj = [None] * vertices

        # Add a weighted adge to the graph
        def add_edge(self, source, destination, weight):

            # create a node for the destination
            new_node = Node(destination, weight)

            # Link the new node to the existing adjacency List
            new_node.next = self.adj[source]

            # Make the new node the first node in the adjacency list
            self.adj[source] = new_node

        # Display the adjacency
        def display(self):

            for i in range(self.vertices):

                
                print(i, end=" -> ")

                current = self.adj[i]

                while current is not None:

                    # Display the adjacent vertex and edge weight
                    print(f"{current.vertex}({current.weight})", end = " -> ")

                    # Move to the next adjacent node
                    current = current.next

                print("None")

        def dijkstra(self, start):

            # store the shortedt distance from the source vertex
            distance = [float('inf')] * self.vertices

            # keep track of the visited vertices
            visited  = [False] * self.vertices

            # Distance from the source vertex to intself is 0
            distance[start] = 0

            for _ in range(self.vertices):

                # find the unvisited vertex with the smallest distance
                min_distance = float('inf')
                current_vertex = -1

                if not visited[i] and distance[i] < min_distance:
                    min_distance = distance[i]
                    current_vertex = 1

            
                


