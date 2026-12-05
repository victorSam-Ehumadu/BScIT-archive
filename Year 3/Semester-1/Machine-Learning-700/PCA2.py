# Principal Component Analysis (PCA)

import matplotlib.pyplot as plt
import pandas as pd
import numpy as np

from sklearn.decomposition import PCA
from sklearn.preprocessing import StandardScaler

# Fix random seed for reproducibility
np.random.seed(42)

# Generate data
X = np.random.rand(100, 1) * 10

# Create Y with strong correlation to X
Y = X * 2 + np.random.normal(0, 1, (100, 1))

# Create DataFrame
df = pd.DataFrame(np.hstack((X, Y)), columns=["Feature X", "Feature Y"])

# Standardize the data
scaler = StandardScaler()
df_scaled = scaler.fit_transform(df)

# Apply PCA
pca = PCA(n_components=2)
df_pca = pca.fit_transform(df_scaled)

# Plot before and after PCA
plt.figure(figsize=(12, 5))

# Before PCA
plt.subplot(1, 2, 1)
plt.scatter(df["Feature X"], df["Feature Y"], alpha=0.5)
plt.title("Before PCA: Original Features")
plt.xlabel("Feature X")
plt.ylabel("Feature Y")
plt.grid()

# After PCA
plt.subplot(1, 2, 2)
plt.scatter(df_pca[:, 0], df_pca[:, 1], alpha=0.5)
plt.title("After PCA: Transformed Features")
plt.xlabel("Principal Component 1")
plt.ylabel("Principal Component 2")
plt.grid()

plt.tight_layout()
plt.show()