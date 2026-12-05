print("Pell sequence: ")

def pell_recursive(n, p0=0, p1=1):

    if n == 0:
        return p0
    elif n == 1:
        return p1
    else:
        # p1 becomes the second last term, and p0 becomes the last term, of the last two terms
        return pell_recursive(n - 1, p1, 2 * p1 + p0)

# Print the first 6 terms of Pell's sequence
for i in range(6):
    print(pell_recursive(i), end=" ")