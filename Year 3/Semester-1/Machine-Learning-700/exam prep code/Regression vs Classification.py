# REGRESSION
from sklearn.linear_model import LinearRegression

# A regression model predicts a continuous value (e.g. a price in Rand)
reg_model = LinearRegression()
reg_model.fit(X_train, y_train)

# predict() here returns real numbers, e.g. array([320450.75])
predictions = reg_model.predict(X_test)

# CLASSIFICATION
from sklearn.neighbors import KNeighborsClassifier
from sklearn.metrics import accuracy_score

# A classification model predicts a discrete class label (e.g. "spam" or "not spam")
# k-NN classifies a new point based on the majority class among its 5 nearest neighbours
knn_model = KNeighborsClassifier(n_neighbors=5)
knn_model.fit(X_train, y_train)

# predict() here returns class labels, e.g. array(['setosa', 'versicolor' ...])
y_pred = knn_model.predict(X_test)

# accuracy_score only makes sense for classification - comparing predicted vs actual labels
accuracy = accuracy_score(y_test, y_pred)
print(f"Accuracy: {accuracy:.2f}")

