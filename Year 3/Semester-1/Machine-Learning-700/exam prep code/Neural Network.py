# SINGLE PERCEPTRON

def step_function(x: float) -> float:
    # Fires (returns 1.0) if x is 0 or greater, otherwise stays off (returns 0.0)
    return 1.0 if x >= 0 else 0.0

def perceptron_output(weights, bias, x) -> float:
    # dot(weights, x) = weighted sum of every input
    # + bias -> shifts the decision boundary
    calculation = sum(w_i * x_i for w_i, x_i in zip(weights, x)) + bias
    return step_function(calculation)

# Example: an AND gate only fires (1) if BOTH inputs are 1
and_weights = [2.0, 2.0]
and_bias = -3.0

assert perceptron_output(and_weights, and_bias, [1, 1]) == 1.0   # 2 + 2 - 3 = 1 -> fires
assert perceptron_output(and_weights, and_bias, [0, 1]) == 0.0   # 0 + 2 - 3 = -1 -> off


# FEED-FORWARD NETWORK (MULTIPLE SINGLE PERCEPTRON USING KERAS/TENSORFLOW)

from tensorflow import keras
from tensorflow.keras import layers

# Sequential layers stacked one after another: input -> hidden -> hidden -> output
model = keras.Sequential([
    # Input layer implicitly defined by input_shape; first hidden layer has 16 neurons
    layers.Dense(16, activation='relu', input_shape=(X_train.shape[1],)),
    # A second hidden layer - deeper networks can learn more complex patterns
    layers.Dense(8, activation='relu'),
    # Output layer: 1 neuron + sigmoid -> outputs a probability for binary classification
    layers.Dense(1, activation='sigmoid')
])

# Compile: choose optimiser, loss function, and metric to track during training
model.compile(optimizer='adam', loss='binary_crossentropy', metrics=['accuracy'])

# Train the network for a fixed number of passes over the training data (epochs)
model.fit(X_train, y_train, epochs=20, batch_size=16, validation_split=0.2)
