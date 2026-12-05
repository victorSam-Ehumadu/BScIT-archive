for row in range(0,3):
    for col in range(0,3):
        if (row + col == 2):
            print("*",end=" ")
        else:
            print(" ",end=" ")
    for col in range(4):
        if row == 0:
            print("*",end=" ")
    for col in reversed(range(0,6)):
        if (row + col == 2):
            print("*",end=" ")
        else:
            print(" ",end=" ")
    print()

for row in range(0,4):
    for col in range(0,5):
        if row - col == 2:
            print()