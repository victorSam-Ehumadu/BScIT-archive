def primer(entNum):
    count=0

    for prime in range(2, entNum-1):
        if entNum%prime == 0:
            count = count+1
    if count >= 1:
        print('This is not a prime number')
    else:
        print('This is a prime number')

thenum = int(input('Enter a number: '))
primer(thenum)