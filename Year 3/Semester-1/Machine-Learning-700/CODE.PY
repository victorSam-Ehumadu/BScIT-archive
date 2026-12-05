import numpy as np
import matplotlib.pyplot as plt
from sklearn.preprocessing import PolynomialFeatures
from sklearn.pipeline import make_pipeline
from sklearn.linear_model import LinearRegression

# Generate synthetic data

# Set random seed for reproducible results (same random numbers each run)
np.random.seed(0)
# Create 30 random numbers in [0,1), scale to [0,10], then sort them
x = np.sort(np.random.rand(30) * 10)
# Generate targets as sin(x) plus Gaussian noise (std=0.2)
y = np.sin(x) + np.random.normal(0, 0.2, len(x))

# Reshape x to a column vector with shape (n_samples, 1) for scikit-learn
x = x.reshape(-1, 1)

# Prepare a dense set of x values for plotting smooth model predictions
x_plot = np.linspace(0, 10, 100).reshape(-1, 1)

# Define model descriptions and their polynomial degrees for comparison
# (fixed missing comma after the first tuple)
models = [
    ("Underfitting (degree=1)", 1),
    ("Good Fit (degree=4)", 4),
    ("Overfitting (degree=15)", 15)
]

# Create a wide figure (12x5 inches) for plotting multiple subplots
plt.figure(figsize=(12, 4))

for i, (title, degree) in enumerate(models, 1):  # iterate models with 1-based index (used for subplot position) and unpack title, degree
    # Create a polynomial regression model using a pipeline
    model = make_pipeline(PolynomialFeatures(degree), LinearRegression())
    # Fit the model to the training data
    model.fit(x, y)
    # Predict outputs for the dense x values for plotting
    y_plot = model.predict(x_plot)

    # Create a subplot for the current model (1 row, 3 columns, position i)
    plt.subplot(1, 3, i)
    # Plot original data points as red circles
    plt.scatter(x, y, color='red', label='Data Points')
    # Plot the model's predictions as a blue line
    plt.plot(x_plot, y_plot, color='blue', label='Model Prediction')
    # Set title and labels for axes
    plt.title(title)
    plt.xlabel('x')
    plt.ylabel('y')
    plt.legend()  # Show legend to differentiate data points and model prediction
    plt.show()  # Display the plot for the current model