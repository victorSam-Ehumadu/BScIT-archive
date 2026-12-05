import numpy as np
from sklearn.linear_model import LinearRegression
from sklearn.preprocessing import PolynomialFeatures
from sklearn.pipeline import make_pipeline
from sklearn.metrics import mean_squared_error

# Simulate data with a true non-linear (sine) pattern plus random noise
np.random.seed(42)
X = np.linspace(0, 10, 50).reshape(-1, 1)
y = np.sin(X).ravel() + np.random.normal(0, 0.2, 50)

# HIGH BIAS model: a plain straight line - too simple to capture the curve (underfits)
high_bias_model = LinearRegression()
high_bias_model.fit(X, y)

# HIGH VARIANCE model: a degree 10 polynomial - flexible enough to chase every noisy point
high_variance_model = make_pipeline(
    PolynomialFeatures(degree=10),
    LinearRegression()
)
high_variance_model.fit(X, y)

# Compare training error: the high variance model will show a much LOWER training error,
# but that low error does NOT mean it generalises better to new data
print("High-bias training MSE:", mean_squared_error(y, high_bias_model.predict(X)))
print("High-variance training MSE:", mean_squared_error(y, high_variance_model.predict(X)))