import numpy as np
import matplotlib.pyplot as plt

'''
The code simulates a simple mobile robot driving toward a target point using a PID controller on its HEADING(steering) and scores how we well it did with a penalty(cost) function.

Contents:
1. Robot model - simple 20 differential- drive kinematics
2. PID heading controller
3. Simulation loop
4. Penalty(cost) function - scores the run: error, overshoot, time taken, control effort
5. Gain timing by search - tries several(kp, kd) pairs and picks the one with the LOWEST penalty
6. Plotting - Visualizes the robots path
'''

class Robot:
    # 1. Robot Model
    # We are using a simple 'unicycle' kinematic model: the robot has a position(x, y), a heading angle(theta), moves forward at speed v and turns at rate omega(angular velocity rad/s).
    # v - speed at which the robot moves
    # theta - the angle the robot makes/moves on
    # path x, y - coordinates of the destination
    '''
    x_dot = v * cos(theta)
    y_dot = v * cos(theta)
    theta_dot = omega
    '''
    def __init__(self, x=0.0, y=0.0, theta=0.0):
        self.x = x
        self.y = y
        self.theta = theta
        self.path_x = [x]
        self.path_y = [y]

    # Advance the robots state by one step dt, given a forward velocity command v and a turning rate command omega.
    def step(self, v, omega, dt):
        self.x += v * np.cos(self.theta) * dt
        self.y += v * np.sin(self.theta) * dt
        self.theta += omega * dt

        # Keep heading wrapped to[-pi, pi] so errors don't grow unbounded
        self.theta = np.arctan2(np.sin(self.theta), np.cos(self.theta))
        self.path_x.append(self.x)
        self.path_y.append(self.y)
        
class PIDController:
    '''
    A discrete-time PID controller with anti-winding clamping - Used to prevent our robot from moving and hitting random obstacles and misjudging the object for the destination object wile on its way.
    
    2. PID Heading Controller
    The PID controller is used to control the robot's heading. It takes in the error between the desired heading and the current heading 
    and outputs a control signal (omega) to adjust the robot's heading. It looks at the angle from the robot to the target, compares it to the
    robot's current heading, and turn (omega) to close thats angular error.

    e(t) = angle_to_target(t) - theta(t)            (wrapped to [-pi, pi])
    omega(t) = Kp * e(t) + Ki * integral[e(t)dt] + Kd * derivative(e(t))/dt
    '''

    def __init__(self, Kp, Ki, Kd, dt, integral_limits=(-5.0, 5.0)):
        self.Kp = Kp
        self.Ki = Ki
        self.dt = dt
        self.integral_min, self.integral_max = integral_limits
        self._integral = 0.0
        self._prev_error = 0.0

    def reset(self):
        self._integral = 0.0
        self._prev_error = 0.0

    def update(self, error):
        p_terms = self.Kp * error
        self._integral += error * self.dt
        self._integral = max(self.integral_min, min(self._integral, self.integral_max))
        i_term = self.Ki * self._integral
        derivative = (error - self._prev_error) / self.dt
        d_term = self.Kd * derivative
        self._prev_error = error
        return p_terms + i_term + d_term