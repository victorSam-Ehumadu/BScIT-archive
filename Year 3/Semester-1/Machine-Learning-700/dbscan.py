import numpy as np
import matplotlib.pyplot as plt

from sklearn.cluster import DBSCAN

X = np.array([
    [1, 2],
    [2, 2],
    [2, 3],
    [8, 7],
    [12, 7],
    [8, 8],
    [25, 80]
])

# eps is the maximum distance between 2 points to be considered a neighbor

# create db scane
dbscan = DBSCAN(eps=3, min_samples=2)

# train model
labels = dbscan.fit_predict(X)

# print cluster labels
print(labels)

# plot cluster
plt.scatter(X[:, 0], X[:, 1], c = labels, cmap = 'rainbow')

plt.title("DB Scan Clustering")
plt.xlabel("X values")
plt.ylabel("Y values")

plt.show()