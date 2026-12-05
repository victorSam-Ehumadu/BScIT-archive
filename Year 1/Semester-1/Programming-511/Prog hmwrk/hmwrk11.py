def bow_tie():
    s=0
    x=5
    for i in range(1,6):
        print(" "*s,"* "*x)
        s+=1
        x-=1
    for i in range(1,6):
        s-=1
        x+=1
        print(" "*s, "* "*x)
bow_tie()