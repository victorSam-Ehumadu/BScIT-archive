Username1 = "Steven"                       # User's Correct Username
Password1 = "steven1"                      # User's Correct Password
Username2 = (input("Enter Username :"))    # User enter's Username that is either correct or incorrect 
Password2 = (input("Enter Password :"))    # User enter's Password that is either correct or incorrect 

if Username1 == Username2 and Password1 == Password2 :        # Use of Logical and Relational Operators to connect both subjects
    print("Username and Password Is Correct, Welcome", str(Username1), "!")    # When Username AND Password is correct                 
else :
    print("Username or Password Is Incorrect! Please try again.")   # When Username and/or Password is incorrect