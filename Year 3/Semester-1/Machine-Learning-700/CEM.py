"""
Main Clustering Evaluation Metrics:

1. Silhouette Score

    - measures how similar a point is to its own cluster compared to other clusters
    - The score range from -1 to 1:
    - close to 1 --> well-clustered
    - around 0 --> overlapping clusters
    - close to -1 --> incorrect clustering
    - Formula: s = b-a/max(a,b)
        where: 
        a --> average distance to points in the same cluster
        b --> average distance to points in the nearest cluster

    from sklearn.metrics import silhouette_score
    from sklearn.cluster import KMeans

    Kmeans = Kmeans(n_clustering = 3)
    labels = Kmeans.fit_predict(X)

    score = silhouette_score(X, labels)
    print(scores)

2. Inertia (WCSS)

    - Inertia measuers how close points are to their cluster centroid
    - Also called Within-Cluster Sum of Square (WCSS)
    - Lower values are better
    - Formula: sum of (xi - c)^2 for i = 1 till n
        Where: 
        xi --> data point
        c --> centroid

    kmeans = Kmeans(n_cluster = 3)
    kmeans.fit(X)

    print(kmeans.inertia_)

    - Important Note:
    - Lower inertia usually means better clustering but inertia always decreases as K increases
    - This is why we use the elbow method


3. Davies-Bouldin Index

    - DBI measures cluster similarity and cluster separation
    - Low DBI value --> better clusters
    - high DBI value --> poor clustering

      from sklearn.metrics import davies_bouldin_score
      score = davies_bouldin_score(X, labels)
      print(score)
    
4. Calinski-Harabasz Index

    - Measures:
      between-cluster separation
      within-cluster compactness
    - Higher values are better

      from sklearn.metrics import calinski_harabasz_score

      score = calinski_harabasz_score(X, labels)

      print(score)

"""