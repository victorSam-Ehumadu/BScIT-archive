from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split

# STEP 1: split FIRST, before any scaling happens
X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

scaler = StandardScaler()

# STEP 2: fit_transform on TRAINING data only - the scaler learns mean/std from train rows only
X_train_scaled = scaler.fit_transform(X_train)

# STEP 3: transform (NOT fit_transform) on the test set - reuse the training mean/std,
# never recalculate statistics from test data
X_test_scaled = scaler.transform(X_test)

