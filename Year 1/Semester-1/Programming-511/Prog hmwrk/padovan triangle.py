term0, term1, term2, term3 = 1, 1, 1, 1
for row in range(0,7):
    for col in range(0,7):
        if (row + col ==3) or (col- row == 3) or (row + col == 9) or (row - col ==3):
            print(term0,end="")
            term3 = term0 + term1
            term0 = term1
            term1 = term2
            term2 = term3
        else:
            print(" ",end="")
    print()