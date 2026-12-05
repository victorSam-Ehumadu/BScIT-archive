(1) Robot vs. Automated System

While both technologies reduce human intervention, they differ fundamentally in adaptability, sensing, and decision-making.

Automated: 
Follows a strict, pre-programmed sequence of instructions. Adaptability is Low. Cannot handle unexpected changes or variations in the environment. Can be purely software (e.g., automated email replies) or fixed machinery (e.g., a traditional assembly line press). exmple: A washing machine running a timed cycle, or a traffic light on a fixed timer.

Robot:
Senses its environment, processes data, and acts physically upon the world (Sense-Plan-Act loop). Adaptability is High. Uses sensors and AI to adapt to dynamic obstacles or changing conditions. Always has a physical body (actuators, motors, end-effectors) that interacts with the physical world. An autonomous vacuum (Roomba) mapping a room and avoiding pets, or a self-driving car.

(2) Sensors and Kalman Filter Fusion

Why Sensor Fusion?
Single sensors are noisy, have blind spots, or fail under certain conditions (e.g., cameras fail in the dark; GPS fails indoors; IMUs drift over time). Sensor fusion combines data from multiple sensors to produce a state estimate that is more accurate and reliable than any single sensor could provide.

How a Kalman Filter Works
A Kalman Filter is an optimal recursive algorithm used to estimate the true state (e.g., position and velocity) of a system over time from noisy measurements. It operates in a continuous two-step loop:

Predict Step (Time Update):
Uses a mathematical motion model (physics) and the previous state to predict where the robot should be right now.
Result: A predicted state and an increased uncertainty (covariance), because motion models aren't perfect (e.g., wheel slip).
Update Step (Measurement Update):
Reads new data from sensors (e.g., GPS, LiDAR).

Calculates the Kalman Gain (K), which decides how much to trust the sensor measurement versus the prediction based on their respective noise levels.
Combines the prediction and measurement to produce the final, refined state estimate and reduces uncertainty.

Camera - Measures/use: Colour, shapes, objects. Limitations: Lighting and occlusion 
LiDAR - Measures/use: Distance and spatial maps using laser pulses. Limitation: Cost; adverse conditions 
RADAR - Measures/use: Range and relative speed using radio waves. Limitation: Lower spatial detail than cameras 
Ultrasonic Close - Measures/use: range distance using sound. Limitation: Limited range and resolution 
IMU - Measures/use: Acceleration and angular velocity. Limitation: Drift when integrated over time 

(3) Centralised vs. Distributed Systems (Multi-Robot / Swarm)

When managing multiple robots or nodes, architecture dictates how decisions are made.

Centralised Architecture
How it works: One central "master" computer collects data from all robots, computes all paths/decisions, and sends commands back out.

Control:
One central controller coordinates robots. 

Information:
Central controller can combine global information.

Communication:
Robots report to controller; star topology. 

Scalability:
Controller may become a computation or bandwidth bottleneck.

Failure:
Controller failure may stop coordination unless redundancy exists. 

Complexity:
Often easier to implement, monitor and debug.

Optimisation:
Can achieve strong global optimisation with enough resources. 

Pros: Globally optimal decisions; easier to program and monitor; avoids conflicts easily.
Cons: Single point of failure (if the central server crashes, all robots stop); high communication bandwidth required; scales poorly as the number of robots grows.

Distributed (Decentralised) Architecture
How it works: Each robot has its own onboard processor, makes its own local decisions based on local sensors, and communicates peer-to-peer with nearby robots.

Control:
Robots make local decisions and exchange information. 

Information:
Each agent usually has partial local information. 

Communication:
Direct agent-to-agent messages; often mesh. 

Scalability:
Often scales better by sharing workload. 

Failure:
Individual failures may be tolerated if coordination is robust.

Complexity:
More complex protocols, testing and consistency. 

Optimization:
Local decisions may not produce the best global solution. 

Pros: High fault tolerance (if one robot fails, the rest continue); scales effortlessly to hundreds of robots; low latency (no waiting for a central server).
Cons: Sub-optimal global behavior; harder to coordinate complex global tasks; potential for deadlocks or emergent issues.

(4) The Raft Consensus Algorithm
In distributed robotics or computing, nodes must agree on shared data (e.g., a shared map or task list) even if some nodes crash or lose connection. Raft achieves this consensus by breaking the problem into three clear parts:

Leader Election:
Nodes start as Followers. If a follower doesn't hear from a Leader within a randomized election timeout, it becomes a Candidate, votes for itself, and requests votes from peers.
The candidate that gets a majority of votes becomes the Leader and sends periodic heartbeats to maintain authority.

Log Replication:
All client changes go through the Leader.
The Leader appends the command to its log and sends it to all Followers. Once a majority of Followers confirm they have written the entry, the Leader commits it and notifies Followers to apply it.

Safety:
Raft guarantees that a Candidate cannot win an election unless its log contains all previously committed entries, ensuring no committed data is ever lost.

why does each node use randomised election timeout?

so that followers don't all start elections at the exact same time and get stuck in repeated split votes

• Prevents simultaneous candidates: If every node had the same fixed timeout and the leader crashed, multiple followers could hit their timeout together, become candidates at once, and split the votes so nobody gets a majority.

• Lets one node win quickly: Spreading timeouts out means one follower usually hits its timer first, requests votes, wins a majority, and sends heartbeats to stop other nodes from starting competing elections.

• Breaks ties on retries: If a split vote still happens, candidates pick a new random timeout for the next term, making it much more likely that a single node wins on the retry rather than deadlocking.

• Avoids fixed single-point bottlenecks: You don't need central coordination to pick who goes first, and if the node with the shortest timer happens to be offline, another random node will step up without long, predictable stalls.

Raft code:

import asyncio
from enum import Enum

class NodeState(Enum):
    FOLLOWER = 1
    CANDIDATE = 2
    LEADER = 3

class RaftNode:
    def __init__(self, node_id, other_nodes=None):
        self.node_id = node_id
        self.other_nodes = other_nodes if other_nodes else []
        self.state = NodeState.FOLLOWER
        self.current_term = 0
        self.voted_for = None

    async def start_election(self):
        """Initiates a Raft leader election when a follower times out."""
        self.state = NodeState.CANDIDATE                  # 1. become a candidate
        self.current_term += 1                            # 2. move to the next term
        self.voted_for = self.node_id                     # 3. vote for yourself
        
        votes_received = 1  # Starts at 1 because the candidate voted for itself
        
        # Request votes from all peer nodes in the cluster
        for node in self.other_nodes:
            if await self.request_vote(node):
                votes_received += 1
                
        # Total nodes N = len(self.other_nodes) + 1 (peers + self)
        total_nodes = len(self.other_nodes) + 1
        majority = (total_nodes // 2) + 1                 # 4. votes needed in a cluster of N nodes
        
        # Check if we won the election
        if votes_received >= majority:
            await self.become_leader()
        else:
            # Election failed or split vote; revert back to follower
            self.state = NodeState.FOLLOWER

    async def request_vote(self, peer_node):
        """Sends a RequestVote RPC to a peer node."""
        print(f"[Node {self.node_id}] Requesting vote from Node {peer_node.node_id} for Term {self.current_term}")
        return peer_node.handle_vote_request(self.current_term, self.node_id)

    def handle_vote_request(self, candidate_term, candidate_id):
        """Peer logic for deciding whether to grant a vote."""
        # If candidate's term is higher, update own term and reset vote
        if candidate_term > self.current_term:
            self.current_term = candidate_term
            self.state = NodeState.FOLLOWER
            self.voted_for = None

        # Grant vote if candidate is at least up-to-date and we haven't voted yet this term
        if candidate_term == self.current_term and (self.voted_for is None or self.voted_for == candidate_id):
            self.voted_for = candidate_id
            print(f"[Node {self.node_id}] Voted YES for Node {candidate_id}")
            return True
            
        print(f"[Node {self.node_id}] Voted NO for Node {candidate_id}")
        return False

    async def become_leader(self):
        """Transitions the node to Leader and sends initial heartbeats."""
        self.state = NodeState.LEADER
        print(f"*** [Node {self.node_id}] Won election! Now LEADER for Term {self.current_term} ***")

# --- Simulation Example (3-Node Cluster) ---
async def main():
    # Create 3 nodes
    node1 = RaftNode(1)
    node2 = RaftNode(2)
    node3 = RaftNode(3)

    # Connect peers
    node1.other_nodes = [node2, node3]
    node2.other_nodes = [node1, node3]
    node3.other_nodes = [node1, node2]

    # Trigger an election on Node 1
    await node1.start_election()

if __name__ == "__main__":
    asyncio.run(main())

(5) AI Ethics in a Hospital Setting
Deploying AI and robotics in healthcare introduces critical ethical challenges that must be managed:

Patient Privacy & Data Security: Medical AI requires massive datasets. Hospitals must strictly anonymize patient records and comply with laws (like HIPAA/POPIA) to prevent breaches of sensitive health data.

Algorithmic Bias & Fairness: If an AI diagnostic tool is trained mostly on data from one demographic, it may misdiagnose underrepresented groups. Training datasets must be diverse and audited regularly.

Accountability & Liability: If an AI-assisted surgical robot or diagnostic system makes a fatal error, who is responsible—the doctor, the hospital, or the software developer? Clear legal frameworks and human-in-the-loop oversight are essential.

Explainability (The "Black Box" Problem): Doctors and patients cannot blindly trust a diagnosis without knowing why. Medical AI must be interpretable so clinicians can verify its reasoning.

Autonomy & Informed Consent: Patients have the right to know when AI is being used in their care and to opt for human-led treatment.

(6) Debugging a PID Controller

P: responds in proportion to the current error (Kp gain) (1). I: accumulates past error over time to remove steady-state error (1). D: responds to the rate of change of error to damp the response and reduce overshoot (1).

A PID (Proportional-Integral-Derivative) controller continuously calculates an error value and applies a correction to keep a system at a desired target (setpoint).

u(t) = Kp * e(t) + Ki ∫ e(t) * dt + Kd * [de(t)/dt]

Definitions of Terms & Gains
u(t) — Control Output: The signal sent to the actuator (e.g., motor voltage, wheel speed, or heater power) at time t.

e(t) — Error: The difference between where you want to be and where you currently are: e(t)=Setpoint (Target)−Measured Value (Sensor Reading)

Kp— Proportional Gain (The "Present"):
Multiplies the current error (e(t)).
Role: Provides the main driving force. The farther the robot is from the target, the harder it pushes toward it.

Ki— Integral Gain (The "Past"):
Multiplies the accumulated sum of past errors (∫ e(t)dt) over time.
Role: Eliminates lingering steady-state error. If a small error persists (e.g., due to friction, weight, or a slope), the integral builds up over time until the motor has enough power to reach the exact target.

Kd— Derivative Gain (The "Future"):
Multiplies the rate of change of the error (de(t)/dt)—essentially how fast the robot is approaching the target.
Role: Acts as a damper or brake. If the robot is rushing toward the target too fast, the derivative term slows it down early to prevent overshooting and oscillating.

Symptoms and How to Fix Them

System is sluggish / never reaches the target. Kp is too low. Gradually increase Kp to make the response faster and stronger.

Violent oscillations / overshooting back and forth Kp is too high, or Kd is too low. Decrease Kp, or increase Kd to add damping (braking effect).

Steady-state error (stops just short of the target due to friction/gravity). Ki is zero or too low. Slowly increase Ki to accumulate small errors over time and push the system to the exact target.

Huge overshoot after being stuck (Integral Windup). The I term accumulated a massive value while the robot was blocked. Implement integral clamping (cap the maximum value of the I term) or reset it when the error changes sign.

Jittery / vibrating motors (high-frequency noise). Kd is amplifying sensor noise. Decrease Kd or apply a low-pass filter to the sensor readings before computing the derivative.

(7) OpenCV: cv2, imread, Grayscale, Edges, and Brightness

import sys
import numpy as np
import cv2

def main():
    # # Use a path given on the command line, otherwise our generated test image.
    # image_path = sys.argv[1] if len(sys.argv) > 1 else "path_to_image.jpg"
    # if len(sys.argv) <= 1:
    #     make_test_image(image_path)

    # ---------------------------
    # 2.5.1 Reading an image
    # ---------------------------
    # cv2.imread loads the file into a NumPy array in BGR order.
    image = cv2.imread("images\image.jpg")

    # It's good practice to check if the image has been loaded properly.
    # imread does NOT crash on a wrong path; it quietly returns None.
    if image is not None:
        print("Image loaded successfully!")
    else:
        print("Failed to load image.")
        return

    print("Image shape (height, width, channels):", image.shape)

    # ----------------------------
    # 2.5.2 Displaying an image
    # ----------------------------
    # Un-comment these lines on a computer with a screen. (They are commented
    # out so the script also runs on servers without a display.)
    # cv2.imshow('Displayed Image', image)
    # cv2.waitKey(0)            # Wait indefinitely for a key press
    # cv2.destroyAllWindows()   # Destroy all windows once a key is pressed

    # ------------------------
    # 2.5.3 Saving an image
    # ------------------------
    # imwrite chooses the format from the file extension (.jpg, .png ...).
    cv2.imwrite('path_to_save_new_image.jpg', image)

    # -----------------------------------
    # 2.5.4 Scaling (resizing) an image
    # -----------------------------------
    # Why resize? Smaller images need less computer power, which matters when
    # a robot has to process many camera frames every second.

    # Option A: resize by specifying exact dimensions.
    # NOTE the order is (width, height), which is the opposite of image.shape!
    new_width, new_height = 800, 600
    resized_image = cv2.resize(image, (new_width, new_height))

    # Option B: resize by specifying a scaling factor.
    scale_percent = 50     # reduces the size to 50% of its original
    # image.shape[1] is the width and image.shape[0] is the height.
    width = int(image.shape[1] * scale_percent / 100)
    height = int(image.shape[0] * scale_percent / 100)
    resized_image = cv2.resize(image, (width, height))
    print("Resized to 50%:", resized_image.shape)

    # -------------------------
    # 2.5.5 Rotating an image
    # -------------------------
    # Rotation uses a small 2x3 "transformation matrix". It tells OpenCV how
    # to move every pixel. The matrix is built from three ingredients:
    center = (image.shape[1] // 2, image.shape[0] // 2)   # rotate about the middle
    angle = 90                                            # angle in degrees
    scale = 1.0                                           # 1.0 = keep the same size

    # NOTE: the guide's comment says "clockwise", but in OpenCV a POSITIVE
    # angle turns the picture COUNTER-clockwise. Use angle = -90 for clockwise.
    rotation_matrix = cv2.getRotationMatrix2D(center, angle, scale)

    # warpAffine applies the matrix to every pixel. The last argument is the
    # output size (width, height). Keeping the original size means the corners
    # of a non-square image can be cut off after a 90 degree turn.
    rotated_image = cv2.warpAffine(image, rotation_matrix,
                                   (image.shape[1], image.shape[0]))

    # --------------------------
    # 2.5.6 Cropping an image
    # --------------------------
    # Define the region of interest (ROI) coordinates.
    start_row, start_col = 100, 100    # starting coordinates of the ROI (top-left)
    end_row, end_col = 400, 400        # ending coordinates of the ROI (bottom-right)

    # Because an image is a NumPy array, cropping is just "array slicing":
    # take rows start_row..end_row and columns start_col..end_col.
    # Real-world use: a robot crops to just the traffic light and ignores the rest.
    cropped_image = image[start_row:end_row, start_col:end_col]
    print("Cropped shape:", cropped_image.shape)

    # Save the results so you can open and inspect them.
    cv2.imwrite('resized.jpg', resized_image)
    cv2.imwrite('rotated.jpg', rotated_image)
    cv2.imwrite('cropped.jpg', cropped_image)
    print("Saved resized.jpg, rotated.jpg and cropped.jpg")


if __name__ == "__main__":
    main()

(8.i) A* simple
import heapq   # priority queue: always gives us the lowest-f square first


def astar(grid, start, goal):
    """
    Simple A* pathfinding algorithm for 2D grids.

    Args:
        grid:  2D list where 0 = walkable, 1 = obstacle
        start: starting position as (row, col)
        goal:  goal position as (row, col)

    Returns:
        List of (row, col) positions from start to goal, or None if no path.
    """

    def heuristic(pos1, pos2):
        """Manhattan distance heuristic: blocks across + blocks down."""
        return abs(pos1[0] - pos2[0]) + abs(pos1[1] - pos2[1])

    def get_neighbors(pos):
        """Return the valid squares we can step to (up, down, left, right)."""
        row, col = pos
        neighbors = []

        # (-1, 0) = up one row, (1, 0) = down, (0, -1) = left, (0, 1) = right
        for dr, dc in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
            new_row, new_col = row + dr, col + dc

            # Must be inside the grid AND not a wall.
            if (0 <= new_row < len(grid) and
                    0 <= new_col < len(grid[0]) and
                    grid[new_row][new_col] == 0):
                
                neighbors.append((new_row, new_col))

        return neighbors

    # The "open list" holds squares waiting to be explored, ordered by f.
    # Each entry is (f_cost, g_cost, position, path_so_far).
    # heapq compares the first item first, so the lowest f comes out first.
    open_list = [(0, 0, start, [start])]

    # Best g_cost we have found so far for each square we have visited.
    visited = {}

    while open_list:
        # Take the most promising square (lowest f).
        f_cost, g_cost, current_pos, path = heapq.heappop(open_list)

        # If we already reached this square just as cheaply (or cheaper), skip.
        if current_pos in visited and visited[current_pos] <= g_cost:
            continue

        # Record the cost of the best way we know to reach this square.
        visited[current_pos] = g_cost

        # Reached the goal? The path we carried along is the answer.
        if current_pos == goal:
            return path

        # Otherwise, look at every square we can step to from here.
        for neighbor in get_neighbors(current_pos):
            # Every step costs 1, so g grows by 1.
            new_g_cost = g_cost + 1

            # Skip if we have already found a route this good or better.
            if neighbor in visited and visited[neighbor] <= new_g_cost:
                continue

            # f = g + h: real cost so far plus estimated cost remaining.
            h_cost = heuristic(neighbor, goal)
            new_f_cost = new_g_cost + h_cost

            # Extend the path and queue this neighbour for later.
            new_path = path + [neighbor]
            heapq.heappush(open_list, (new_f_cost, new_g_cost, neighbor, new_path))

    # The open list ran empty without reaching the goal: no route exists.
    return None


def print_grid_with_path(grid, path=None):
    """Print the grid in text form, with the path drawn on top if given."""
    if path is None:
        path = []

    path_set = set(path)   # a set makes "is this square on the path?" fast
    for i, row in enumerate(grid):
        line = ""
        for j, cell in enumerate(row):
            pos = (i, j)
            if pos in path_set:
                if pos == path[0]:
                    line += "S "      # Start
                elif pos == path[-1]:
                    line += "G "      # Goal
                else:
                    line += "* "      # Path
            elif cell == 1:
                line += "[]"          # Obstacle
            else:
                line += ". "          # Empty space
        print(line)


# -------------------
# Example usage
# -------------------
if __name__ == "__main__":
    # 0 = walkable, 1 = obstacle
    test_grid = [
        [0, 0, 0, 1, 0, 0, 0],
        [0, 1, 0, 1, 0, 1, 0],
        [0, 1, 0, 0, 0, 1, 0],
        [0, 0, 0, 1, 1, 1, 0],
        [1, 1, 0, 0, 0, 0, 0],
        [0, 0, 0, 1, 1, 1, 1],
        [0, 0, 0, 0, 0, 0, 0]
    ]

    start_pos = (0, 0)   # top-left corner
    goal_pos = (6, 6)    # bottom-right corner

    print("Simple A* Algorithm Demo")
    print("=" * 30)
    print("Original Grid:")
    print_grid_with_path(test_grid)

    path = astar(test_grid, start_pos, goal_pos)

    if path:
        print(f"\nPath found! Length: {len(path)} steps")
        print("Grid with path:")
        print_grid_with_path(test_grid, path)

        print("\nPath coordinates:")
        for i, pos in enumerate(path):
            print(f"  Step {i}: {pos}")
    else:
        print("\nNo path found!")

    # Test an impossible case ON PURPOSE: a solid wall across the middle.
    print("\n" + "=" * 30)
    print("Testing impossible path:")

    blocked_grid = [
        [0, 0, 0],
        [1, 1, 1],   # wall blocking the way
        [0, 0, 0]
    ]

    print_grid_with_path(blocked_grid)

    impossible_path = astar(blocked_grid, (0, 0), (2, 2))

    if impossible_path:
        print("Path found:")
        print_grid_with_path(blocked_grid, impossible_path)
    else:
        print("No path found (as expected)")

(8ii) A* manhattan
import heapq


def heuristic(a, b):
    """Manhattan distance: how many blocks across plus how many blocks down."""
    return abs(a[0] - b[0]) + abs(a[1] - b[1])


def astar(grid, start, goal):
    """
    A* pathfinding on a grid (0 = free, 1 = obstacle).
    Returns the path as a list of (row, col) squares AFTER the start square,
    ending at the goal, or None if there is no path.
    """
    open_list = []                          # priority queue of (f_score, node)
    heapq.heappush(open_list, (0, start))   # start with f_score = 0
    came_from = {}                          # breadcrumbs: node -> where we came from
    g_score = {start: 0}                    # cheapest known cost from start to each node

    while open_list:
        # Take the node with the lowest f_score. The "_" means we ignore the
        # f value itself and only keep the position.
        _, current = heapq.heappop(open_list)

        # If we have arrived, rebuild the path by following the breadcrumbs.
        if current == goal:
            path = []
            while current in came_from:
                path.append(current)
                current = came_from[current]
            return path[::-1]               # reverse: we built it goal -> start

        # Try the four neighbours: up, down, left, right.
        for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
            neighbor = (current[0] + dx, current[1] + dy)

            # Must be inside the grid and not an obstacle.
            if (0 <= neighbor[0] < len(grid) and
                    0 <= neighbor[1] < len(grid[0]) and
                    grid[neighbor[0]][neighbor[1]] == 0):

                temp_g = g_score[current] + 1   # one more step than the current square

                # Is this a better way to reach the neighbour than any before?
                if temp_g < g_score.get(neighbor, float('inf')):
                    g_score[neighbor] = temp_g
                    f = temp_g + heuristic(neighbor, goal)   # f = g + h
                    heapq.heappush(open_list, (f, neighbor))
                    came_from[neighbor] = current            # leave a breadcrumb

    return None   # nothing left to explore and the goal was never reached


# ------------------
# Example usage
# ------------------
if __name__ == "__main__":
    # Create a 10x10 grid of zeros (all free space).
    grid = [[0] * 10 for _ in range(10)]

    # Add a wall (obstacle) along row 5, from column 3 to column 7.
    for i in range(3, 8):
        grid[5][i] = 1

    # Start and goal positions as (row, col).
    start, goal = (2, 2), (7, 7)

    # Run A*.
    path = astar(grid, start, goal)

    # Draw the result: S = start, G = goal, * = path, [] = wall, . = empty.
    for i in range(10):
        row = ""
        for j in range(10):
            if (i, j) == start:
                row += "S "
            elif (i, j) == goal:
                row += "G "
            elif (i, j) in (path or []):
                row += "* "
            elif grid[i][j] == 1:
                row += "[]"
            else:
                row += ". "
        print(row)

    if path:
        print(f"\nPath length: {len(path)} steps")

(9) Q-Learning:

a) Definitions & Warehouse Robot Examples

Agent: The decision-maker or learner that interacts with the environment.
Example: The autonomous warehouse robot.

State (s): A representation of the current situation or configuration of the agent in the environment.
Example: The robot's current (x,y) grid coordinates and battery level.

Action (a): Any valid move or operation the agent can execute to transition between states.
Example: Moving North, South, East, West, or picking up a shelf.

Reward (r): Immediate numerical feedback received from the environment after taking an action, indicating how good or bad that action was.
Example: +50 for delivering a package to the packing station; −10 for colliding with an obstacle.

Exploration vs. Exploitation Trade-off & Epsilon-Greedy Policy
The Trade-off:
Exploitation means choosing the best-known action based on current knowledge to maximize immediate reward.
Exploration means trying new, random actions to discover potentially better paths or rewards that haven't been seen yet.
Conflict: Pure exploitation gets stuck in sub-optimal routines; pure exploration wastes time acting randomly.

Epsilon-Greedy ( E
E-greedy) Policy:
Generates a random number between 0 and 1.
With probability 
E (epsilon), the agent explores by picking a random action.
With probability 1−E, the agent exploits by picking the action with the highest Q-value in the current state. E typically starts high (e.g., 1.0) and decays over time so the agent explores early on and exploits later.

What the Q-Table Stores
The Q-Table is a lookup table (matrix) indexed by states (rows) and actions (columns).
Each cell Q(s,a) stores the expected cumulative future reward (quality value) of taking action a while in state s, assuming the agent follows the optimal policy thereafter.


Q-Learning code:
# Q-Learning:
import numpy as np
import random

num_states = 3
num_actions = 2

# Initialize the Q-table with zeros
Q = np.zeros((num_states, num_actions))

'''
Set the learning parameters --> Telling the robot how it should behave
- Control how the robot learns from its experiences
- Learning rate: controls how much the new information changes the existing Q-value. A higher value means that robot learns more from the recent experiences.
- Discount rate: determines how much the robot values future rewards compared with immediate rewards. A value closer to 1 gives more importance to future rewards.

- exploration rate: gives the robot a 20% chance of selecting a random action to exploore alternatives, rather than choosing the action with the highest Q-value. 

- training episodes: specifies how many times the training process is repeated to help the robot learn suitable actions.
'''

alpha = 0.1  # learning rate
gamma = 0.9  # discount factor
epsilon = 0.2  # exploration rate
episodes = 5000  # traning episodes

# Return a reward based on the current state and action
def get_reward(state, action):
    if state == 0 and action == 0:
        return -10  # low battery and delivery is risky
    elif state == 0 and action == 1:
        return 5  # recharging at low battery is safe
    elif state == 1 and action == 0:
        return 10  # delivering at random battery level is acceptable
    elif state == 1 and action == 1:
        return 0  # recharging at medium battery level is unnecessary
    elif state == 2 and action == 0:
        return 10
    elif state == 2 and action == 1:
        return -5  # recharging at high battery level is wasteful

def new_state(state, action):
    if action == 1:  # recharge
        return min(state + 1, 2)  # increase battery up to high
    else:
        return max(state - 1, 0)  # decreases battery level down to low

# Train the Q-learning model over multiple episodes
for episode in range(episodes):
    state = random.randint(0, 2)

    # Select an action using the epsilon-greedy exploration
    if random.uniform(0, 1) < epsilon:
        # Explore by selecting a random action
        action = random.randint(0, 1)
    else:
        # Exploit by selecting the action with the highest Q-value
        action = np.argmax(Q[state])

    # Obtain the reward for the selected action
    reward = get_reward(state, action)

    # Update the Q-value using the Q-learning update rule
    Q[state][action] += alpha * (reward + gamma * np.max(Q[new_state(state, action)]) - Q[state][action])

# Display the learned Q-table
print("Learned Q-table: ")

# Define readable names for the states and actions
actions = ["deliver", "recharge"]
states = ["low", "medium", "high"]

# Print the Q-values for each battery state
for s in range(num_states):
    print(
        f"{states[s]:>6}: "
        f"{[(a, round(Q[s][i], 2)) for i, a in enumerate(actions)]}"
    )

import numpy as np
import random

num_states, num_actions = 3, 2
Q = np.zeros((num_states, num_actions))  # 1: empty Q-table of zeros
alpha, gamma, epsilon, episodes = 0.1, 0.9, 0.2, 5000


def next_state(state, action):
  if action == 1:  # recharge
    return min(state + 1, num_states - 1)  # 2: increase battery state up to max (2)
  else:  # deliver
    return max(state - 1, 0)


# Helper reward function so the script is complete and runnable
def get_reward(state, action):
  if action == 0:  # deliver
    return 10 if state > 0 else -10  # reward delivery if charged, penalize if empty
  return -1  # small cost to recharge


for episode in range(episodes):
  state = random.randint(0, 2)
  if random.random() < epsilon:  # 3: explore with probability epsilon
    action = random.randint(0, 1)
  else:
    action = int(np.argmax(Q[state]))  # 4: exploit the best known action
  reward = get_reward(state, action)
  new_state = next_state(state, action)
  # 5: Q-learning update rule
  Q[state, action] += alpha * (
      reward + gamma * np.max(Q[new_state]) - Q[state, action]
  )

print("Learned Q-table:\n", Q)

Bellman update formula:
Q(s,a) <-- Q(s,a) + a[r + ymaxa'Q(s',a') - Q(s,a)]

• Q(s, a): Current estimated value of taking action a in state s.
• α (learning rate): How much new information overrides the old value, usually between 0 and 1.
• r (reward): Immediate reward received after taking action a in state s.
• γ (discount factor): How much future rewards matter compared to immediate rewards, usually between 0 and 1.
• maxa'Q(s', a'): Best estimated future value from the next state s' across all possible next actions a'.
• r + ymaxa'Q(s',a') - Q(s,a) (TD error): The gap between what the agent just observed/projected and what it previously expected

PID Code:
import time

# Define the target position for the robot
setpoint = 100.0

# Initialize the PID parameters
Kp = 0.0  # Proportional gain
Ki = 0.2  # Integral gain
Kd = 0.1  # Derivative gain

# Initialize the PID variables
current_position = 0.0
integral = 0.0
previous_error = 0.0
dt = 0.1  # Time interval between calculations

# Simulates the robot moving towards the target and current position
for step in range(100):

    error = setpoint - current_position

    # Calculates the proportional term
    proportional = Kp * error

    # Accumulates the error over time
    integral += error * dt
    integral_term = Ki * integral

    # Calculates how quickly the error is changing
    derivative = (error - previous_error) / dt
    derivative_term = Kd * derivative

    # Calculates the PID control output
    output = proportional + integral_term + derivative_term

    # Simulates the robot responding to the control output
    current_position += output * dt

    # Display the current results
    print(f"Step: {step + 1}")
    print(f"Error: {error:.2f}")
    print(f"Control output: {output:.2f}")
    print(f"Robot position: {current_position:.2f}")
    print()

    # Store the current error for the next iteration
    previous_error = error

    time.sleep(dt)

PID code using class:

class PID:
    # FIX (Line 2): Removed extra spaces inside __init__ so Python recognizes the constructor
    def __init__(self, kp, ki, kd, setpoint):
        self.kp = kp                                        # line 3
        self.ki = ki
        self.kd = kd
        self.setpoint = setpoint
        self.integral = 0
        self.prev_error = 0

    def update(self, measurement, dt):
        # FIX 1 (Line 11): Inverted error sign.
        # Original: error = measurement - self.setpoint (causes positive feedback / runaway)
        error = self.setpoint - measurement                 # line 11

        # FIX 2 (Line 12): Integral was overwritten (=) instead of accumulated (+=).
        # Original: self.integral = error * dt (forgets all past errors)
        self.integral += error * dt                         # line 12

        # FIX 3 (Line 13): Derivative was not divided by dt (rate of change = de/dt).
        # Original: derivative = error - self.prev_error
        derivative = (error - self.prev_error) / dt if dt > 0 else 0  # line 13

        output = (self.kp * error
                  + self.ki * self.integral
                  + self.kd * derivative)                   # line 16

        self.prev_error = error
        return output                                       # line 18


# --- Example Usage / Test Simulation ---
if __name__ == "__main__":
    # Initialize PID controller with target setpoint = 100.0
    pid = PID(kp=1.2, ki=0.5, kd=0.05, setpoint=100.0)
    
    current_value = 0.0
    dt = 0.1  # Time step of 0.1 seconds

    for step in range(1, 16):
        control_signal = pid.update(current_value, dt)
        # Simulate a simple system responding to the control output
        current_value += control_signal * dt
        print(f"Step {step:2d} | Measurement: {current_value:6.2f} | Control Output: {control_signal:6.2f}")

Search and rescue code:

import random

# Environment Setup (4x4 Collapsed Building Floor Plan)
# 0 = free floor, 1 = rubble (blocked), 2 = fire (hazard), 3 = survivor (goal)
grid = [
    [0, 0, 0, 0],
    [0, 1, 0, 2],
    [0, 0, 0, 1],
    [2, 0, 0, 3]
]

start = (0, 0)
ROWS = 4
COLS = 4
N_ACTIONS = 4  # 0 = up, 1 = down, 2 = left, 3 = right


# Task a: Define the step(state, action) function
def step(state, action):
    """
    Executes an action from the current state and returns (next_state, reward, done).
    """
    row, col = state

    # Calculate intended new coordinates based on action
    if action == 0:    # Up
        new_row, new_col = row - 1, col
    elif action == 1:  # Down
        new_row, new_col = row + 1, col
    elif action == 2:  # Left
        new_row, new_col = row, col - 1
    elif action == 3:  # Right
        new_row, new_col = row, col + 1
    else:
        raise ValueError("Invalid action")

    # Rule 4a: Check if the robot moves off the grid
    if new_row < 0 or new_row >= ROWS or new_col < 0 or new_col >= COLS:
        return state, -5, False  # Stay in place, penalty -5

    cell_type = grid[new_row][new_col]

    # Rule 4b: Moving into rubble (1)
    if cell_type == 1:
        return state, -5, False  # Stay in place, penalty -5

    # Rule 2: Reaching the survivor (3)
    if cell_type == 3:
        return (new_row, new_col), 100, True  # Reward +100, episode ends

    # Rule 3: Entering fire (2)
    if cell_type == 2:
        return (new_row, new_col), -50, True  # Reward -50, episode ends

    # Rule 5: Any other valid move onto free floor (0)
    return (new_row, new_col), -1, False


# Helper functions for Q-Learning
def choose_action(Q, state, epsilon):
    """Selects an action using the epsilon-greedy strategy."""
    if random.random() < epsilon:
        return random.randint(0, N_ACTIONS - 1)  # Explore
    
    # Exploit: choose action with highest Q-value for the current state
    q_values = Q[state]
    max_q = max(q_values)
    # Break ties randomly if multiple actions have the same max Q-value
    best_actions = [i for i, q in enumerate(q_values) if q == max_q]
    return random.choice(best_actions)


def train_robot():
    """Trains the Search and Rescue Robot using Q-Learning."""
    # Initialize Q-table: dictionary mapping every (row, col) state to 4 action values [0.0, 0.0, 0.0, 0.0]
    Q = {(r, c): [0.0] * N_ACTIONS for r in range(ROWS) for c in range(COLS)}

    # Training Parameters from Whiteboard
    alpha = 0.1
    gamma = 0.9
    epsilon = 1.0
    epsilon_decay = 0.995
    min_epsilon = 0.05
    episodes = 500
    max_steps = 50

    for episode in range(episodes):
        state = start
        
        for _ in range(max_steps):
            # 1. Choose action
            action = choose_action(Q, state, epsilon)
            
            # 2. Take step in environment
            next_state, reward, done = step(state, action)
            
            # 3. Update Q-value using the Bellman equation
            best_next_q = max(Q[next_state])
            Q[state][action] += alpha * (reward + gamma * best_next_q - Q[state][action])
            
            # 4. Move to next state
            state = next_state
            
            # End episode early if survivor reached or robot entered fire
            if done:
                break

        # Decay epsilon after each episode, clamping at min_epsilon (0.05)
        epsilon = max(min_epsilon, epsilon * epsilon_decay)

    return Q


def test_learned_path(Q):
    """Demonstrates the optimal path learned by the robot after training."""
    action_names = ["UP", "DOWN", "LEFT", "RIGHT"]
    state = start
    path = [state]
    total_reward = 0

    print("\n--- Testing Learned Optimal Route ---")
    for _ in range(20):
        # Pure exploitation (epsilon = 0)
        best_action = Q[state].index(max(Q[state]))
        next_state, reward, done = step(state, best_action)
        
        print(f"At {state} -> Action: {action_names[best_action]:5s} -> Next: {next_state} (Reward: {reward})")
        total_reward += reward
        state = next_state
        path.append(state)
        
        if done:
            break

    print("\nFinal Path Taken:", path)
    print("Total Episode Reward:", total_reward)


# Run training and display the rescued path
if __name__ == "__main__":
    trained_Q = train_robot()
    test_learned_path(trained_Q)