entNum = int(input('Enter a number: '))
count=0

for prime in range(2, entNum-1):
    if entNum%prime == 0:
            count = count+1
if count >= 1:
    print(entNum,' is not a prime number')
else:
    print(entNum,'is a prime number')


