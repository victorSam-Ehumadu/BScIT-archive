# Guessing game
# WANNA PLAY A GAME MAA'AAM!!!
import random
def game():

    #inclusive of 1 and 100
    num = random.randint(1,100)
    #attempts
    attempts = 0
    while attempts < 5:
        guess = int(input("Enter a number :"))
        attempts += 1
        if guess == num:
            print("Correct Guess :)")
            break

        elif guess < num : 
            if attempts < 5:
                print("Use bigger Number")

        elif guess > num : 
            if attempts < 5:
                print("Use Smaller Number")

        if attempts == 5:
            print("You Lose :)")
            
    print("the Correct Number =",num)

game()