import random
def game():
    words = ['Python','Words','Random','Game','Horses','I','Deserve','To','Pass','Amishka']
    randomword = random.choice(words)
    attempts = 0

    while attempts<5:
        guess=input('Enter your word guess: ')
        attempts +=1
        x = 0
        x += 1

        if guess == randomword:
            print('Correct!')
        elif attempts==x:
            print('You have made', x,'attempts')
        if guess != randomword:
            print('Incorrect! Try Again')
    print('The RandomWord is', randomword)
game()