from sklearn.metrics import confusion_matrix, ConfusionMatrixDisplay
import matplotlib.pyplot as plt

# Returns a matrix: rows = actual class, columns = predicted class
cm = confusion_matrix(y_test, y_pred)
print(cm)

# Example output layout for binary classification:
# [ [ TN,  FP ],    <-- Actual Negative Row
#   [ FN,  TP ] ]   <-- Actual Positive Row

# Visualise it as a labelled heatmap - much easier to read in a report or exam answer
disp = ConfusionMatrixDisplay(confusion_matrix=cm, display_labels=["Negative", "Positive"])
disp.plot(cmap="Blues")
plt.title("Confusion Matrix")
plt.show()