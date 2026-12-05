numOne, numTwo, numThree = 0, 0, 1

for i in range(10):
    print(numOne, end=" ")
    res=numOne + numTwo + numThree

    numOne = numTwo
    numTwo = numThree
    numThree = res