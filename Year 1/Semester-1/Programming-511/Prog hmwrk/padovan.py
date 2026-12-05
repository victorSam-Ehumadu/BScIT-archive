n= int(input("enter num: "))

term0,term1,term2,term3 = 1, 1, 1, 1
 
for i in range(n):
    print(term0,end=" | ")
    term3 = term1 + term0
    term0 = term1
    term1 = term2
    term2 = term3