# Loading Data and Separating Features from the Label

# pandas is used to load and inspect tabular data
import pandas as pd

# Load a labelled dataset - each row has known input features AND a known output (species)
df = pd.read_csv("iris.csv")

# X = the input features the model will learn from (everything except the label column)
X = df.drop(columns= [ ' species' ] )

# y = the label/target - this is what supervised learning is trying to predict
y = df [' species' ]

# Quick sanity check: summary statistics help you spot outliers, missing values, or
# badly-scaled columns BEFORE training a model
print (df .describe ())

# Splitting into Train and Test Sets

# train_test_split is the standard way to create an unseen "exam" for the model
from sklearn.model_selection import train_test_split

# test_size = 0.2 -> 20% of the data is held back purely for evaluation
# random_state = 42 makes the split reproducible (same split every run, for marking/grading)
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42
)

# X_train/y_train -> used to fit (teach) the model
# X_test/y_test -> used ONLY to evaluate; the model must never be trained on these rows