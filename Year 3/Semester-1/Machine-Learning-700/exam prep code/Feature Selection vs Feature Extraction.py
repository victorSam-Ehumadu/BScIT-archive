# FEATURE SELECTION: SelectKBest (FILTER METHOD)

from sklearn.feature_selection import SelectKBest, f_classif

# SelectKBest keeps only the k features most statistically correlated with the target
# f_classif runs an ANOVA F-test between each feature and the class label
selector = SelectKBest(score_func=f_classif, k=2)

# fit_transform returns ONLY the selected columns, out of the original feature set
X_selected = selector.fit_transform(X_train, y_train)

# get_support() tells you WHICH original columns were kept (True/False mask)
print("Selected feature mask:", selector.get_support())


# FEATURE EXTRACTION: PCA (CREATES NEW FEATURES)

from sklearn.preprocessing import StandardScaler
from sklearn.decomposition import PCA

# PCA is sensitive to feature scale, so we ALWAYS standardise before applying it
scaler = StandardScaler()
X_scaled = scaler.fit_transform(X_train)

# n_components=2 -> compress all original features down to 2 new "principal components"
# These 2 components are NEW features (linear combinations of the originals),
# not a subset of the original columns
pca = PCA(n_components=2)
X_pca = pca.fit_transform(X_scaled)

# explained_variance_ratio_ shows how much information each new component keeps
print("Variance explained by each component:", pca.explained_variance_ratio_)