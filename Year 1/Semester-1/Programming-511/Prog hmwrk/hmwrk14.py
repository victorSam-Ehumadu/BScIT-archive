for row in range(0,8):                     #stars after each other
    for col in range(0,5):                     #stars with spaces
        if ((col==0 or col==4)and(row!=0)) or ((row==0 or row==3) and (col>0 and col<4)):
            print("*",end='')
        else:
            print(end=" ")       
    print()
    