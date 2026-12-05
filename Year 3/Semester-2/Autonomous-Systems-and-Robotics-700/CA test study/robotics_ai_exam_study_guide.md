# Robotics & Artificial Intelligence: Comprehensive Study Notes

## 1. Robot vs. Automated System

While both technologies reduce human intervention, they differ fundamentally in **adaptability**, **sensing**, and **decision-making**.

| Feature | Automated System | Robot | 
| ----- | ----- | ----- | 
| **Core Function** | Follows a strict, pre-programmed sequence of instructions. | Senses its environment, processes data, and acts physically upon the world (**Sense-Plan-Act** loop). | 
| **Adaptability** | **Low.** Cannot handle unexpected changes or variations in the environment. | **High.** Uses sensors and AI to adapt to dynamic obstacles or changing conditions. | 
| **Physicality** | Can be purely software (e.g., automated email replies) or fixed machinery (e.g., a traditional assembly line press). | Always has a physical body (actuators, motors, end-effectors) that interacts with the physical world. | 
| **Example** | A washing machine running a timed cycle, or a traffic light on a fixed timer. | An autonomous vacuum (Roomba) mapping a room and avoiding pets, or a self-driving car. | 

## 2. Sensors and Kalman Filter Fusion

### Why Sensor Fusion?

Single sensors are noisy, have blind spots, or fail under certain conditions (e.g., cameras fail in the dark; GPS fails indoors; IMUs drift over time). **Sensor fusion** combines data from multiple sensors to produce a state estimate that is more accurate and reliable than any single sensor could provide.

### How a Kalman Filter Works

A **Kalman Filter** is an optimal recursive algorithm used to estimate the true state (e.g., position and velocity) of a system over time from noisy measurements. It operates in a continuous two-step loop:

1. **Predict Step (Time Update):**

   * Uses a mathematical motion model (physics) and the previous state to predict where the robot *should* be right now.

   * *Result:* A predicted state and an increased **uncertainty** (covariance), because motion models aren't perfect (e.g., wheel slip).

2. **Update Step (Measurement Update):**

   * Reads new data from sensors (e.g., GPS, LiDAR).

   * Calculates the **Kalman Gain (**$K$**)**, which decides how much to trust the sensor measurement versus the prediction based on their respective noise levels.

   * Combines the prediction and measurement to produce the final, refined state estimate and reduces uncertainty.

## 3. Centralised vs. Distributed Systems (Multi-Robot / Swarm)

When managing multiple robots or nodes, architecture dictates how decisions are made.

### Centralised Architecture

* **How it works:** One central "master" computer collects data from all robots, computes all paths/decisions, and sends commands back out.

* **Pros:** Globally optimal decisions; easier to program and monitor; avoids conflicts easily.

* **Cons:** **Single point of failure** (if the central server crashes, all robots stop); high communication bandwidth required; scales poorly as the number of robots grows.

### Distributed (Decentralised) Architecture

* **How it works:** Each robot has its own onboard processor, makes its own local decisions based on local sensors, and communicates peer-to-peer with nearby robots.

* **Pros:** **High fault tolerance** (if one robot fails, the rest continue); scales effortlessly to hundreds of robots; low latency (no waiting for a central server).

* **Cons:** Sub-optimal global behavior; harder to coordinate complex global tasks; potential for deadlocks or emergent issues.

## 4. The Raft Consensus Algorithm

In distributed robotics or computing, nodes must agree on shared data (e.g., a shared map or task list) even if some nodes crash or lose connection. **Raft** achieves this consensus by breaking the problem into three clear parts:

1. **Leader Election:**

   * Nodes start as **Followers**. If a follower doesn't hear from a Leader within a randomized *election timeout*, it becomes a **Candidate**, votes for itself, and requests votes from peers.

   * The candidate that gets a majority of votes becomes the **Leader** and sends periodic *heartbeats* to maintain authority.

2. **Log Replication:**

   * All client changes go through the Leader.

   * The Leader appends the command to its log and sends it to all Followers. Once a majority of Followers confirm they have written the entry, the Leader **commits** it and notifies Followers to apply it.

3. **Safety:**

   * Raft guarantees that a Candidate cannot win an election unless its log contains all previously committed entries, ensuring no committed data is ever lost.

### Raft Leader Election Code (Fill-in-the-Blanks Solution)

Here are the exact answers for the four blanks in `start_election`:

1. `self.state = NodeState.CANDIDATE` (Transitions the node into candidate mode).

2. `self.current_term += 1` (Increments the election term number).

3. `self.voted_for = self.node_id` (Records its vote for itself).

4. `majority = (len(self.other_nodes) + 1) // 2 + 1` (In a cluster of $N$ total nodes, where $N = \text{len(other\_nodes)} + 1$, a strict majority is $\lfloor N / 2 \rfloor + 1$).

### Complete Runnable Raft Leader Election Program

```python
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
```

## 5. AI Ethics in a Hospital Setting

Deploying AI and robotics in healthcare introduces critical ethical challenges that must be managed:

* **Patient Privacy & Data Security:** Medical AI requires massive datasets. Hospitals must strictly anonymize patient records and comply with laws (like HIPAA/POPIA) to prevent breaches of sensitive health data.

* **Algorithmic Bias & Fairness:** If an AI diagnostic tool is trained mostly on data from one demographic, it may misdiagnose underrepresented groups. Training datasets must be diverse and audited regularly.

* **Accountability & Liability:** If an AI-assisted surgical robot or diagnostic system makes a fatal error, who is responsible—the doctor, the hospital, or the software developer? Clear legal frameworks and **human-in-the-loop** oversight are essential.

* **Explainability (The "Black Box" Problem):** Doctors and patients cannot blindly trust a diagnosis without knowing *why*. Medical AI must be interpretable so clinicians can verify its reasoning.

* **Autonomy & Informed Consent:** Patients have the right to know when AI is being used in their care and to opt for human-led treatment.

## 6. Debugging a PID Controller

A **PID (Proportional-Integral-Derivative)** controller continuously calculates an error value and applies a correction to keep a system at a desired target (setpoint).

$$
u(t) = K_p e(t) + K_i \int e(t) dt + K_d \frac{de(t)}{dt}
$$

### Definitions of Terms & Gains

* $u(t)$ **— Control Output:** The signal sent to the actuator (e.g., motor voltage, wheel speed, or heater power) at time $t$.

* $e(t)$ **— Error:** The difference between where you want to be and where you currently are:
  

  $$
  e(t) = \text{Setpoint (Target)} - \text{Measured Value (Sensor Reading)}
  $$

* $K_p$ **— Proportional Gain (The "Present"):**

  * Multiplies the **current error** ($e(t)$).

  * **Role:** Provides the main driving force. The farther the robot is from the target, the harder it pushes toward it.

* $K_i$ **— Integral Gain (The "Past"):**

  * Multiplies the **accumulated sum of past errors** ($\int e(t) dt$) over time.

  * **Role:** Eliminates lingering **steady-state error**. If a small error persists (e.g., due to friction, weight, or a slope), the integral builds up over time until the motor has enough power to reach the exact target.

* $K_d$ **— Derivative Gain (The "Future"):**

  * Multiplies the **rate of change of the error** ($\frac{de(t)}{dt}$)—essentially how fast the robot is approaching the target.

  * **Role:** Acts as a **damper or brake**. If the robot is rushing toward the target too fast, the derivative term slows it down early to prevent overshooting and oscillating.

### Symptoms and How to Fix Them

| Problem / Symptom | Likely Cause | Debugging Fix | 
| ----- | ----- | ----- | 
| **System is sluggish / never reaches the target** | $K_p$ is too low. | Gradually increase $K_p$ to make the response faster and stronger. | 
| **Violent oscillations / overshooting back and forth** | $K_p$ is too high, or $K_d$ is too low. | Decrease $K_p$, or increase $K_d$ to add damping (braking effect). | 
| **Steady-state error** (stops just short of the target due to friction/gravity) | $K_i$ is zero or too low. | Slowly increase $K_i$ to accumulate small errors over time and push the system to the exact target. | 
| **Huge overshoot after being stuck** (*Integral Windup*) | The $I$ term accumulated a massive value while the robot was blocked. | Implement **integral clamping** (cap the maximum value of the $I$ term) or reset it when the error changes sign. | 
| **Jittery / vibrating motors** (high-frequency noise) | $K_d$ is amplifying sensor noise. | Decrease $K_d$ or apply a low-pass filter to the sensor readings before computing the derivative. | 

### Full Complete Corrected PID Code

Below is the fully corrected `PID` class with inline comments detailing the four fixes from the buggy version:

```python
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
```

## 7. OpenCV: `cv2`, `imread`, Grayscale, Edges, and Brightness

In Python, OpenCV is imported as `cv2`. Note that OpenCV loads color images in **BGR (Blue-Green-Red)** format, not RGB.

### Complete OpenCV Code Example

```python
import cv2
import numpy as np

# 1. Load an image using imread
# Flags: cv2.IMREAD_COLOR (default), cv2.IMREAD_GRAYSCALE, cv2.IMREAD_UNCHANGED
image = cv2.imread("sample_image.jpg", cv2.IMREAD_COLOR)

# Always check if the image loaded properly to avoid NoneType errors
if image is None:
    print("Error: Could not load image. Check the file path.")
    exit()

# 2. Convert to Grayscale
# Reduces image from 3 channels (BGR) to 1 channel (intensity 0-255) for faster processing
gray_image = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)

# 3. Adjust Brightness (and Contrast)
# Formula: new_pixel = alpha * old_pixel + beta
# alpha = contrast (1.0 = no change), beta = brightness (+ increases, - decreases)
bright_image = cv2.convertScaleAbs(image, alpha=1.0, beta=50)   # Increase brightness by 50
dark_image = cv2.convertScaleAbs(image, alpha=1.0, beta=-50)    # Decrease brightness by 50

# 4. Edge Detection (Canny Edge Detector)
# Step A: Blur slightly to remove camera noise so false edges aren't detected
blurred = cv2.GaussianBlur(gray_image, (5, 5), 0)
# Step B: Apply Canny edge detection (threshold1=100, threshold2=200)
edges = cv2.Canny(blurred, 100, 200)

# 5. Display the results
cv2.imshow("Original", image)
cv2.imshow("Grayscale", gray_image)
cv2.imshow("Brightened", bright_image)
cv2.imshow("Canny Edges", edges)

# Wait indefinitely for a key press, then close all windows cleanly
cv2.waitKey(0)
cv2.destroyAllWindows()
```

## 8. Complete A\* (A-Star) Pathfinding Program

**A\*** finds the shortest path on a grid by evaluating nodes using the cost function:

$$
f(n) = g(n) + h(n)
$$

* $g(n)$: Exact cost from the start node to node $n$.

* $h(n)$: Heuristic (estimated) cost from node $n$ to the goal (typically **Manhattan distance** for 4-directional grids).

```python
import heapq  # Used for the priority queue (always pops the node with the lowest f-score)

def heuristic(a, b):
    """Calculate Manhattan distance between two grid points (row, col)."""
    return abs(a[0] - b[0]) + abs(a[1] - b[1])

def astar(grid, start, goal):
    """
    Finds the shortest path from start to goal on a 2D grid.
    0 = walkable path, 1 = obstacle
    """
    rows, cols = len(grid), len(grid[0])
    
    # Priority queue stores tuples: (f_score, g_score, current_position)
    open_set = []
    heapq.heappush(open_set, (0 + heuristic(start, goal), 0, start))
    
    # Dictionary to reconstruct the path once the goal is reached
    came_from = {}
    
    # Stores the cheapest known g_score to reach each cell
    g_score = {start: 0}
    
    # Possible movement directions: Up, Down, Left, Right
    directions = [(-1, 0), (1, 0), (0, -1), (0, 1)]
    
    while open_set:
        # Pop the node with the lowest f_score
        current_f, current_g, current = heapq.heappop(open_set)
        
        # Check if we reached the goal
        if current == goal:
            path = []
            while current in came_from:
                path.append(current)
                current = came_from[current]
            path.append(start)
            return path[::-1]  # Reverse path to go from start -> goal
            
        # Explore valid neighbors
        for dr, dc in directions:
            neighbor = (current[0] + dr, current[1] + dc)
            
            # 1. Check grid boundaries
            if 0 <= neighbor[0] < rows and 0 <= neighbor[1] < cols:
                # 2. Check if the cell is an obstacle
                if grid[neighbor[0]][neighbor[1]] == 1:
                    continue
                
                # Each step has a movement cost of 1
                tentative_g = current_g + 1
                
                # If this path to neighbor is better than any previous one, record it
                if neighbor not in g_score or tentative_g < g_score[neighbor]:
                    came_from[neighbor] = current
                    g_score[neighbor] = tentative_g
                    f_score = tentative_g + heuristic(neighbor, goal)
                    heapq.heappush(open_set, (f_score, tentative_g, neighbor))
                    
    return None  # Return None if no path exists

# --- Example Usage ---
warehouse_grid = [
    [0, 0, 0, 0, 0],
    [0, 1, 1, 1, 0],
    [0, 0, 0, 1, 0],
    [0, 1, 0, 0, 0],
    [0, 0, 0, 0, 0]
]

start_pos = (0, 0)
goal_pos = (4, 4)

shortest_path = astar(warehouse_grid, start_pos, goal_pos)
print("Shortest Path:", shortest_path)
```

## 9. Q-Learning: Theory & Whiteboard Activity 1 Solutions

### Q-Learning Theory (Whiteboard 1: Questions a, b, c)

#### a) Definitions & Warehouse Robot Examples

* **Agent:** The decision-maker or learner that interacts with the environment.

  * *Example:* The autonomous warehouse robot.

* **State (**$s$**):** A representation of the current situation or configuration of the agent in the environment.

  * *Example:* The robot's current $(x, y)$ grid coordinates and battery level.

* **Action (**$a$**):** Any valid move or operation the agent can execute to transition between states.

  * *Example:* Moving North, South, East, West, or picking up a shelf.

* **Reward (**$r$**):** Immediate numerical feedback received from the environment after taking an action, indicating how good or bad that action was.

  * *Example:* $+50$ for delivering a package to the packing station; $-10$ for colliding with an obstacle.

#### b) Exploration vs. Exploitation Trade-off & Epsilon-Greedy Policy

* **The Trade-off:**

  * **Exploitation** means choosing the best-known action based on current knowledge to maximize immediate reward.

  * **Exploration** means trying new, random actions to discover potentially better paths or rewards that haven't been seen yet.

  * *Conflict:* Pure exploitation gets stuck in sub-optimal routines; pure exploration wastes time acting randomly.

* **Epsilon-Greedy (**$\epsilon$**-greedy) Policy:**

  * Generates a random number between $0$ and $1$.

  * With probability $\epsilon$ (epsilon), the agent **explores** by picking a random action.

  * With probability $1 - \epsilon$, the agent **exploits** by picking the action with the highest Q-value in the current state.

  * $\epsilon$ typically starts high (e.g., $1.0$) and decays over time so the agent explores early on and exploits later.

#### c) What the Q-Table Stores

* The **Q-Table** is a lookup table (matrix) indexed by **states** (rows) and **actions** (columns).

* Each cell $Q(s, a)$ stores the **expected cumulative future reward** (quality value) of taking action $a$ while in state $s$, assuming the agent follows the optimal policy thereafter.

### Complete Q-Learning Program (Whiteboard 1: Question d)

Here is the completed code from the first whiteboard, including the Bellman update formula:

$$
Q(s, a) \leftarrow Q(s, a) + \alpha \left[ r + \gamma \max_{a'} Q(s', a') - Q(s, a) \right]
$$

```python
import random

def choose_action(Q, state, epsilon, n_actions):
    """Selects an action using an epsilon-greedy policy."""
    if random.random() < epsilon:
        # BLANK 1: Return a random action for exploration
        return random.randint(0, n_actions - 1)
    
    # Otherwise, exploit: return the index of the action with the highest Q-value
    return Q[state].index(max(Q[state]))

def update_q(Q, s, a, r, s_next, alpha, gamma):
    """Updates the Q-table entry using the Bellman equation."""
    # BLANK 2: Compute the best Q-value available for the next state
    best_next = max(Q[s_next])
    
    # BLANK 3: Write the Q-Learning update rule using alpha, gamma, r, and best_next
    Q[s][a] = Q[s][a] + alpha * (r + gamma * best_next - Q[s][a])

# --- Complete Working Example Loop ---
if __name__ == "__main__":
    n_states = 5
    n_actions = 2
    # Initialize Q-table with zeros (5 states x 2 actions)
    Q_table = [[0.0 for _ in range(n_actions)] for _ in range(n_states)]
    
    alpha = 0.1    # Learning rate
    gamma = 0.9    # Discount factor
    epsilon = 0.2  # Exploration rate
    
    current_state = 0
    action = choose_action(Q_table, current_state, epsilon, n_actions)
    reward = 10
    next_state = 1
    
    update_q(Q_table, current_state, action, reward, next_state, alpha, gamma)
    print("Updated Q-Table:", Q_table)
```

## 10. Search and Rescue Robot (Whiteboard 2 - 20 Marks)

This complete, self-contained Python program uses **only Python and the `random` module** to solve the exact problem specifications from the second whiteboard.

### Problem Summary & Rules

* **Grid (**$4 \times 4$**):** `0` = free floor, `1` = rubble (blocked), `2` = fire (hazard), `3` = survivor (goal).

* **Start:** `(0, 0)`

* **Actions:** `0 = up`, `1 = down`, `2 = left`, `3 = right`

* **Rewards & Transitions:**

  * Reaching survivor (`3`): reward `+100`, episode ends (`done = True`).

  * Entering fire (`2`): reward `-50`, episode ends (`done = True`).

  * Moving into rubble (`1`) or off the grid: robot stays in its current position, reward `-5`, `done = False`.

  * Any other valid move (`0`): reward `-1`, `done = False`.

* **Hyperparameters:** `alpha = 0.1`, `gamma = 0.9`, `epsilon = 1.0` (decays by `* 0.995` per episode, minimum `0.05`), `500` episodes, max `50` steps per episode.

### Full Commented Python Solution

```python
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
```