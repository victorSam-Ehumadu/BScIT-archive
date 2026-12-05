number = int(input("Enter a number :"))     # Number we want the factorial of
factorial = 1                               #Factorial
increment=1
while increment<=number:               
    factorial= factorial*increment          # Finding the new f value
    increment+=1                            # incrementing by 1 until i=n
print("the factor of",str(number),"is",str(factorial))