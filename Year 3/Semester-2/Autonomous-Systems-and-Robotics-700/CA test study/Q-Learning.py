# Q-Learning:
import numpy as np
import random

'''
Define states
 - 1 = medium
 - 2 = high
'''

'''
Define actions:
- 0 = deliver
- 1 = recharge
'''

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