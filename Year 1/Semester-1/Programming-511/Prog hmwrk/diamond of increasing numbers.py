n = int(input("Enter a number: "))
for row in range(n):
    k=row+1
    for col in range(n-row-1):                  # n = 4, prints for spaces
        print(" ",end="  ")
    for col in range(row+1):
        print(k,end=" ")
        k-=1
    if row > 0:
        for col in range(row-1):
            print(" ",end=" ")
        for col in range(row+1):
            k+=1
            print(k,end=" ")
    print()

for row in range(1,n):
    k=n-row
    for col in range(row):                  # n = 4, prints for spaces
        print(" ",end="  ")
    for col in range(n-row):
        print(k,end=" ")
        k-=1
    if row < 3:
        for col in range(n-row-2):
            print(" ",end=" ")
        for col in range(n-row):
            k+=1
            print(k,end=" ")
    print()