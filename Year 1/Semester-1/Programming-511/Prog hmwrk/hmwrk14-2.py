a=0
b=6
for i in range(1,6):
    for j in range(1,6):
        if j!=3:
            print(" "*b,"*"," "*a,"*") 
        else:
            print(" "*b,"*","*"*a) 
    a+=1
    b-=1    
            
             
    
    