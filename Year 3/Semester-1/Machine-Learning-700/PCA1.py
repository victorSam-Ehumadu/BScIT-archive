import numpy as np
import pandas as pd
from sklearn.decomposition import PCA
from sklearn.preprocessing import StandardScaler

# ==========================================
# 1. CREATE A DUMMY DATASET (3 Features)
# ==========================================
# Let's pretend we are measuring houses. 
# Feature 1 and Feature 2 will be highly correlated (e.g., Size in sq ft vs Number of Rooms).
np.random.seed(42)
size_sqft = np.random.normal(500, 100, 100)
num_rooms = size_sqft * 0.01 + np.random.normal(0, 0.5, 100)  # Highly correlated to size
age_years = np.random.normal(15, 5, 100)                      # Independent feature

# Combine into a DataFrame
df = pd.DataFrame({
    'Size_SqFt': size_sqft,
    'Num_Rooms': num_rooms,
    'Age_Years': age_years
})

print("--- Original Data (First 5 Rows) ---")
print(df.head(), "\n")

# ==========================================
# 2. PREPROCESSING: STANDARDIZATION
# ==========================================
# Crucial Step: PCA is sensitive to scale! 
# This centers the data (mean=0) and scales it (variance=1).
scaler = StandardScaler()
scaled_data = scaler.fit_transform(df)

# ==========================================
# 3. APPLY PCA (Reduce from 3D to 2D)
# ==========================================
# We instantiate PCA and tell it we want to keep 2 components
pca = PCA(n_components=2)

# Fit the model and transform the scaled data into the new PC space
pca_result = pca.fit_transform(scaled_data)

# Convert the result into a readable DataFrame
df_pca = pd.DataFrame(data=pca_result, columns=['PC1', 'PC2'])

print("--- PCA Reduced Data (First 5 Rows) ---")
print(df_pca.head(), "\n")

# ==========================================
# 4. EVALUATING THE RESULTS (For your Test theory!)
# ==========================================
# Let's see how much variance (information) we kept
explained_variance = pca.explained_variance_ratio_

print("--- PCA Evaluation Metrics ---")
print(f"Variance explained by PC1: {explained_variance[0]:.2%}")
print(f"Variance explained by PC2: {explained_variance[1]:.2%}")
print(f"Total Cumulative Variance Retained: {np.sum(explained_variance):.2%}")

# Look at the Eigenvectors (Loadings)
# This shows how much each original feature contributed to PC1 and PC2
components_df = pd.DataFrame(
    pca.components_, 
    columns=df.columns, 
    index=['PC1', 'PC2']
)
print("\n--- Eigenvectors / Feature Contributions ---")
print(components_df)