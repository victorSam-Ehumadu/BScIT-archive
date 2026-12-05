import numpy as np
import matplotlib.pyplot as plt
from sklearn.linear_model import LinearRegression

# Training data: square footage (X) vs house price in R'000s (y)
# .reshape(-1, 1) turns a 1D array into a 2D column - sklearn always expects 2D input for X
X = np.array([1200, 1500, 1800, 2100, 2500]).reshape(-1, 1)
y = np.array([220, 270, 320, 370, 420])

# Create the model object (untrained at this point)
model = LinearRegression()

# .fit() finds the best m (slope) and b (intercept) using least squares
model.fit(X, y)

# Predict the price of a new, unseen 2000 sqft house
new_house = np.array([[2000]])
predicted_price = model.predict(new_house)
print(f"Predicted price for a 2000 sqft house: R{predicted_price[0]:.2f}K")

# model.coef_ -> the slope (m): how much price changes per extra sqft
# model.intercept_ -> the intercept (b): predicted price when sqft = 0
print("Slope (m):", model.coef_[0])
print("Intercept (b):", model.intercept_)

# Visualise the fitted line against the real data points
plt.scatter(X, y, color="blue", label="Data points")
plt.plot(X, model.predict(X), color="red", label="Regression line")
plt.xlabel("Square Footage")
plt.ylabel("Price (R'000s)")
plt.title("Linear Regression: House Price Prediction")
plt.legend()
plt.show()