classheld=int(input("enter number of classes held"))
classattend=int(input("enter number of classes attend"))
attended = classattend/classheld
if attended < 0.75 :
    print("you are allow to not sit in the exam")
else:
    print("you are allow to sit in the exam")    