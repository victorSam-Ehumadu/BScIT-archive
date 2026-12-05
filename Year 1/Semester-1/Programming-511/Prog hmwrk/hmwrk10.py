def halftriangle():
    s=6
    x=0
    for r in range(1,6):
        s-=1
        x+=1
        print(" "*s,str("*"*x))
    for r in range(1,6):
        x-=1
        s+=1
        print(" "*s,str("*"*x))
halftriangle()