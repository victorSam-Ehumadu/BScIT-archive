size = int(input("Enter the size of the diamond: "))

# Upper half of the diamond
for i in range(1, size + 1):
    for j in range(size - i):
        print(" ", end="")
    for k in range(2 * i - 1):
        print("*", end="")
    print()

# Lower half of the diamond
for i in range(size - 1, 0, -1):
    for j in range(size - i):
        print(" ", end="")
    for k in range(2 * i - 1):
        print("*", end="")
    print()
    