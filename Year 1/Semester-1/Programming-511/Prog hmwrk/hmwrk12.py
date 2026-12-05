import math

r=int(input('Enter a radius :'))
h=int(input('Enter a radius :'))

def RCC():
    
    V = math.ceil(math.pi)*pow(r,2)*h
    SA= 2*math.ceil(math.pi)*pow(r,2)+2*math.ceil(math.pi)*r*h

    print('The Volume of the Right Circular Cylinder is ',V)
    print('The surface area of the Right Circular Cylinder is ',SA)

RCC()