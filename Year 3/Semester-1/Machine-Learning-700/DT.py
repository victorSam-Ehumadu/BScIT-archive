import numpy as np
import pandas as pd
import matplotlib.pyplot as plt
from sklearn.tree import DecisionTreeRegressor, plot_tree
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_squared_error, r2_score

# ── 1. Sample Dataset (KZN Housing) ────────
data = {
    'area_m2': [65,80,95,110,130,150,175,200],
    'rooms':   [2,2,3,3,4,4,5,5],
    'age_yrs': [12,8,15,5,10,2,7,1],
    'price_R': [680000,820000,950000,1100000,
                1350000,1600000,1900000,2300000]
}
df = pd.DataFrame(data)

# ── 2. Split Features and Target ───────────
X = df[['area_m2', 'rooms', 'age_yrs']]
y = df['price_R']

X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42
)

# ── 3. Fit Decision Tree Regressor ─────────
model = DecisionTreeRegressor(
    max_depth=3,            # limit tree depth
    min_samples_split=2,    # min samples to split
    min_samples_leaf=1,     # min samples per leaf
    random_state=42
)
model.fit(X_train, y_train)

# ── 4. Evaluate ────────────────────────────
y_pred = model.predict(X_test)
mse = mean_squared_error(y_test, y_pred)
r2  = r2_score(y_test, y_pred)
print(f"MSE : R{mse:,.0f}")
print(f"RMSE: R{mse**0.5:,.0f}")
print(f"R²  : {r2:.4f}")

# ── 5. Feature Importance ──────────────────
importances = model.feature_importances_
for feat, imp in zip(X.columns, importances):
    print(f"  {feat}: {imp:.4f}")

# ── 6. Predict New Property ────────────────
new_house = pd.DataFrame({
    'area_m2': [120],
    'rooms':   [3],
    'age_yrs': [6]
})
predicted_price = model.predict(new_house)
print(f"Predicted Price: R{predicted_price[0]:,.0f}")

# ── 7. Visualise the Tree ──────────────────
plt.figure(figsize=(12,6))
plot_tree(model, feature_names=X.columns,
          filled=True, rounded=True, fontsize=9)
plt.title("Decision Tree Regressor — KZN Housing")
plt.tight_layout()
plt.show()