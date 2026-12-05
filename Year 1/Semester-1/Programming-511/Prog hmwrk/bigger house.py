for row in range(1,9):

    #Codes for the roof
    for col in range(1,17):
        if (row + col == 9) or (col - row == 8):
            print("*", end="")
        else:
            print(" ", end="")

    print()

for row in range(1,16):

    # Codes for the body of the house
    for col in range(1,17):

    # Codes for the outlines of the house
        if (row == 1 or row == 15) or (col == 1 and row in range(2,15)) or (col == 16 and row in range(2,15)):
            print("*", end="")

    # Codes for the left window
        elif ((row == 3 or row == 7) and col in range(3,8)) or ((col == 3 or col == 7) and row in range(4,7)):
            print("*", end="")
        elif (col == 5 and row in range(4,7)) or (row == 5 and col in range(4,7)):
            print("*", end="")

    # Codes for the right window
        elif ((row == 3 or row == 7) and col in range(10,15)) or ((col == 10 or col == 14) and row in range(4,7)):
            print("*", end="")
        elif (col == 12 and row in range(4,7)) or (row == 5 and col in range(11,14)):
            print("*", end="")

    # Codes for the door
        elif ((col == 7 or col == 10) and row in range(10,15)) or (row == 10 and col in range(7,11)):
            print("*", end="")
        else:
            print(" ", end="")

    print()