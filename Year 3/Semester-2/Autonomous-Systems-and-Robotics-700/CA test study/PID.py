# PID controller:
# A PID (Proportional Integral Derivative) controller helps a robot
# maintain a desired speed, position, or temperature by continuously
# correcting the difference between the target value and the actual value.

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