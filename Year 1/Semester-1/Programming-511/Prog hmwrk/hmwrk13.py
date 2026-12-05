import math

r=int(input('Enter a radius : '))
h=int(input('Enter a height : '))

def RCC():
    
    sa = math.sqrt(math.pow(r,2)+math.pow(h,2))
    A = math.ceil(math.pi)*math.pow(r,2) + math.ceil(math.pi)*r*sa
    V = 1/3*math.ceil(math.pi)*math.pow(r,2)*h

    print('The Surface Area is ',sa)
    print('The Surface Area is ',sa,'Therefor, the Area is ',A)
    print('The Volume is ',V)

RCC()
