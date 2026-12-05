import numpy as np
import matplotlib.pyplot as plt
from sklearn.preprocessing import PolynomialFeatures
from sklearn.linear_model import LinearRegression
from sklearn.pipeline import make_pipeline

# Generate noisy sine wave data - the "true" underlying pattern is non-linear
np.random.seed(0)
X = np.sort(np.random.rand(40, 1) * 10, axis=0)
y = np.sin(X).ravel() + np.random.normal(0, 0.15, X.shape[0])

# degree 1 -> straight line - too simple -> UNDERFITTING
# degree 4 -> reasonable curve -> GOOD FIT / generalises well
# degree 15 -> extremely flexible - chases the noise -> OVERFITTING
degrees = [1, 4, 15]
labels = ["Underfitting (degree=1)", "Good fit (degree=4)", "Overfitting (degree=15)"]

plt.figure(figsize=(15, 4))
for i, degree in enumerate(degrees):
    # Build features & model together: PolynomialFeatures expands X into X, X^2, ... X^degree
    model = make_pipeline(PolynomialFeatures(degree), LinearRegression())
    model.fit(X, y)
    
    X_plot = np.linspace(0, 10, 200).reshape(-1, 1)
    y_plot = model.predict(X_plot)
    
    plt.subplot(1, 3, i + 1)
    plt.scatter(X, y, color="blue", s=15, label="Training data")
    plt.plot(X_plot, y_plot, color="red", label=labels[i])
    plt.title(labels[i])
    plt.legend()

plt.tight_layout()
plt.show()