
# Using import function to import a random
import random

# Using functions
def game():

    # num is the variable that will hold any randomly generated integer between 1 and 50
    num = random.randint(1,50)

    # variable for keeping track of the user's attempts
    attempts = 0

    while attempts < 5:

        # User input for the user's guess
        guess = int(input("Enter your number between 1 and 50: "))

        # Incrementing the user's attempt everytime the user guesses a number
        attempts +=1

        # The following If and elif statements are for different possibilities within the game. Each statement helps assist the user in guessing the correct answer
        if guess == num:
            print("Correct Guess. You win!")

            # If the user guesses the answer correctly, there is no use for the loop to continue, therefor it is broken
            break

        elif guess < num:
            if attempts < 5:
                print("Wrong! Use a Bigger number!")
        
        elif guess > num:
            if attempts <5:
                print("Wrong! Use a Smaller number!")

        if attempts == 5:
            print("Sorry. You Lose!")
    print("The correct number is",num)

# Calling the function
game()














game()