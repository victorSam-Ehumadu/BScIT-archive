from sklearn.metrics import precision_score, recall_score, f1_score, classification_report

# y_test = the TRUE labels
# y_pred = the model's PREDICTED labels

# Precision: of everything predicted positive, how much was correct? TP / (TP + FP)
precision = precision_score(y_test, y_pred)

# Recall: of everything that was ACTUALLY positive, how much did we catch? TP / (TP + FN)
recall = recall_score(y_test, y_pred)

# F1: harmonic mean of precision and recall - punishes a big gap between the two
f1 = f1_score(y_test, y_pred)

print(f"Precision: {precision:.2f}")
print(f"Recall: {recall:.2f}")
print(f"F1 Score: {f1:.2f}")

# classification_report prints precision/recall/F1 for EVERY class in one table -
# very useful for multi-class problems
print(classification_report(y_test, y_pred))