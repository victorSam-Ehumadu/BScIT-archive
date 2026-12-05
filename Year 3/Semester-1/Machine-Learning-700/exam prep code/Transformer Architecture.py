import torch
from torch import nn

class MultiHeadAttention(nn.Module):
    def __init__(self, embed_dim, num_heads):
        super(MultiHeadAttention, self).__init__()
        # embed_dim = size of each word's vector representation
        # num_heads = how many attention "heads" run in parallel, each learning a
        # different type of relationship between words
        self.attention = nn.MultiheadAttention(embed_dim, num_heads)
        
    def forward(self, x):
        # Self-attention: the SAME input x is used as query, key, AND value
        # -> every word attends to every other word in its own sequence
        attn_output, _ = self.attention(x, x, x)
        return attn_output

# Example usage
embed_dim = 64
num_heads = 4
seq_len = 10
batch_size = 1

# Random input standing in for a batch of word embeddings: (seq_len, batch_size, embed_dim)
x = torch.rand(seq_len, batch_size, embed_dim)

mha = MultiHeadAttention(embed_dim, num_heads)
output = mha(x)
print("Output shape:", output.shape) # same shape as input: (seq_len, batch_size, embed_dim)