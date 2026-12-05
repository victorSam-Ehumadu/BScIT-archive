# code for the moon
for row in range(0,7):
    for col in range(0,10):
        if (row == 0 or row == 6 and (col >= 0 and col <= 9)) or (row >= 1 and col == 0) or (row <= 5 and col == 9):
            print(" ",end="")
        else:
           print(" ", end="")
    for col in range(0,10):
        if (row == 0 or row == 6 and (col >= 0 and col <= 9)) or (row >= 1 and col == 0) or (row <= 5 and col == 9):
            print("*",end="")
        else:
           print(" ", end="")
    print()
    print()
for row in range(0,10):
    for col in range(0,10):
        if (row == 0 and (col == 5 or col == 6 or col == 7 or col == 8)):
            print("*", end="")
        elif (col == 8 and (row ==  1 or row == 2 or row == 3 or row == 4)):
            print("*")
        else:
            print(" ", end="")
        
    print()
        