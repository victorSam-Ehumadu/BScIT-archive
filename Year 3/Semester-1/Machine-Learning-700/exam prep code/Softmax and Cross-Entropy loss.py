import math

def softmax(scores):
    # Subtract the max value first purely for numerical stability
    # (prevents math.exp() from overflowing on large numbers); does not change the result
    largest = max(scores)
    exps = [math.exp(s - largest) for s in scores]
    total = sum(exps)
    # Divide each exponentiated score by the total -> values now sum to 1 (a probability)
    return [e / total for e in exps]

# Example: raw network output ("logits") for a 3-class problem
logits = [2.0, 1.0, 0.1]
probabilities = softmax(logits)
print("Probabilities:", probabilities) # e.g. [0.6590, 0.2424, 0.0986]

def cross_entropy_loss(probabilities, actual_index):
    # actual_index = the index of the TRUE class (e.g. 0 for the first class)
    # We only care about the probability the model gave to the CORRECT class
    p_correct = probabilities[actual_index]
    # Negative log likelihood: the lower the probability given to the correct class,
    # the LARGER (worse) this loss becomes
    # + 1e-30 avoids a math error from taking log(0)
    return -math.log(p_correct + 1e-30)

loss = cross_entropy_loss(probabilities, actual_index=0)
print(f"Cross-entropy loss: {loss:.4f}")