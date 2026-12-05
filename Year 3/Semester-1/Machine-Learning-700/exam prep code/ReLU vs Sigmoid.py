# FUNCTION BEHAVIOR CALC

import math

### SIGMOID ###
def sigmoid(t: float) -> float:
    # Squashes ANY real number into the range (0, 1)
    # Problem: for very large t, the curve is almost flat -> gradient ~0 -> "saturation"
    return 1 / (1 + math.exp(-t))

### RELU ###
def relu(x: float) -> float:
    # Returns 0 for any negative input, and the input itself if positive
    # No saturation on the positive side -> gradients keep flowing -> faster, deeper training
    return max(0.0, x)

# Quick comparison across a range of inputs
for t in [-10.0, -1.0, 0.0, 1.0, 10.0]:
    print(f"t={t:>4} | Sigmoid={sigmoid(t):.4f} | ReLU={relu(t):.4f}")


# USING THEM INSIDE A KERAS LAYER

from tensorflow.keras import layers

# ReLU is the default choice for HIDDEN layers in modern deep networks
hidden_layer = layers.Dense(32, activation='relu')

# Sigmoid is still commonly used on the OUTPUT layer for binary classification,
# because its 0-1 range maps naturally onto a probability
output_layer = layers.Dense(1, activation='sigmoid')

