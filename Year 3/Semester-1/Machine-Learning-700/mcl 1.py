import numpy as np

data = np.array([10, 12, 13, 15, 1000])
sorted_data = np.sort(data)

Q1 = np.percentile(sorted_data, 25)
Q3 = np.percentile(sorted_data, 75)

IQR = Q3 - Q1

lower_bound = Q1 - 1.5 * IQR
upper_bound = Q3 + 1.5 * IQR
outliers = sorted_data[(sorted_data < lower_bound) & (sorted_data > upper_bound)]

print("Sorted Data:", sorted_data)
print("Q1:", Q1)
print("Q3:", Q3)
print("IQR:", IQR)
print("Lower Bound:", lower_bound)
print("Upper Bound:", upper_bound)
print("Outliers:", outliers)


# using z score - only used for large datasets of 1000+
mean = np.mean(data)
std = np.std(data)


z_scores = (data - mean) / std
outliers_z = data[np.abs(z_scores) > 3]
print("Mean:", mean)
print("Standard Deviation:", std)  
print("Z-Scores:", z_scores)
print("Outliers (Z-Score):", outliers_z)

