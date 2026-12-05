perfectnum = int(input("Enter a number: "))
x=0
for i in range(1, perfectnum):
    if (perfectnum%i) == 0:
        x=x+i
if x==perfectnum:
    print("It's perfect")
else:
    print("Nah")