person1 = int(input("Enter kevin's age: "))
person2 = int(input("Enter chad's age: "))
person3 = int(input("Enter anthony's age: "))

if (person1 > person2) and (person1 > person3):
    print("kevin is the oldest.")
elif (person2 > person1) and (person2 > person3):
    print("chad is the oldest.")
elif (person3 > person1) and (person3 > person2):
    print("anthony is the oldest.")
else:
    print("they are all the same age")