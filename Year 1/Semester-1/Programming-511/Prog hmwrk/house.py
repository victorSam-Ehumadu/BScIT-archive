# code for roof of house
for row in range(1,7):
    for col in range(1,12):
        if (row == 1 and col == 6) or (row + col == 7) or (col - row == 5):
            print("*",end="")
        else:
            print(" ",end="")
    print()

# code for the body of the house
for row in range(1,10):
    for col in range(1,12):
        if (row == 1 or row == 9) or (row >= 2 and col == 1) or (row <= 8 and col == 11):
            print("*",end="")

        # code for printing the left window
        elif (row == 3 and col == 3) or (row == 3 and col == 4) or (row == 3 and col == 5):
            print("*",end="")
        elif (row == 4 and (col == 3 or col == 5)):
            print("*",end="")
        elif (row == 5 and (col == 3 or col == 4 or col == 5)):
            print("*",end="")

        # code for printing the right window
        elif (row == 3 and (col == 7 or col == 8 or col == 9)):
            print("*",end="")
        elif (row == 4 and (col == 7 or col == 9)):
            print("*",end="")
        elif (row == 5 and (col == 7 or col == 8 or col == 9)):
            print("*",end="")

        # code for door
        elif (row == 6 and (col == 5 or col == 6 or col == 7)):
            print("*",end="")
        elif (row == 7 and (col == 5 or col == 7)):
            print("*",end="")
        elif (row == 8 and (col == 5 or col == 7)):
            print("*",end="")
        
        # prints everything else as a space
        else:
            print(" ",end="")

    print()