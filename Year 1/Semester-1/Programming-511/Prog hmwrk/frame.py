num = int(input("enter number: "))

term0,term1,term2,term3 = 1, 1, 1, 1

for row in range(num):
    for col in range(num):
        if (row == 0 or row == num-1) or (col == 0 or col == num-1):
            print(term0,end="")
            term3= term1 + term0
            term0=term1
            term1=term2
            term2=term3
        else:
            print(" ",end="")
    print()