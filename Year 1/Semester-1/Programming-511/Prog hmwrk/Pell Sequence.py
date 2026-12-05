p0, p1 = 0, 1
print(p0, end=" ")
print(p1, end=" ")
for k in range(6):
    next_term = 2 * p1 + p0
    print(next_term, end=" ")

    p0 = p1
    p1 = next_term
