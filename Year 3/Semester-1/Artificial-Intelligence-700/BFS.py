from collections import deque

class Graph:

    # init is a special method in Python classes. It is called when an instance (object) of the class is created. The purpose of the __init__ method is to initialize the attributes of the class with default or provided values.
    def __init__(self):
        self.adjacency_list = {}
    
    def add_edge(self, node, neighbor):
        if node not in self.adjacency_list:
            self.adjacency_list[node] = []
            self.adjacency_list[node].append(neighbor)

    def bfs(self, start, goal):
        

    
        
