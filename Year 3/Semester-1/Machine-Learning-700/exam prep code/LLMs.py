from transformers import pipeline

# pipeline() wraps model loading + tokenisation + inference into one simple call
# "text-generation" task, using the pretrained "gpt2" model
generator = pipeline("text-generation", model="gpt2")

# max_length caps how many tokens (roughly, word pieces) the model may generate
result = generator("The future of artificial intelligence is", max_length=50)
print(result)
# Output is a list of dicts containing 'generated_text'