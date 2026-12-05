import random

class Dropout:
    def __init__(self, p: float):
        # p = probability that any given neuron is switched off this pass
        self.p = p
        self.train = True # toggled to False at evaluation/prediction time
        self.mask = None

    def forward(self, inputs):
        if self.train:
            # Build a random 0/1 mask; 0 means "drop this neuron's output"
            self.mask = [0 if random.random() < self.p else 1 for _ in inputs]
            # Element-wise multiply: dropped neurons contribute nothing this pass
            return [i * m for i, m in zip(inputs, self.mask)]
        else:
            # At evaluation, ALL neurons are active, but we scale outputs down by (1-p)
            # so the overall signal strength matches what the network saw during training
            return [i * (1 - self.p) for i in inputs]