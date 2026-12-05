Account_number = int(input("Enter your account Number: "))
Account_type = input("Enter your account Type: 'S' for savings and 'C' for checking account: ")
Account_balance = float(input("Enter your current account's balance: "))
Minimum_balance = float(input("Enter your account's minimum balance: "))
print()

if Account_type == 'S':

    print("Welcome to Victor's Bank, Account Number: ",Account_number,". Here are the details to your Savings account: ")
    print()
    print("Your Account Type is: ",Account_type,"- for Savings account.")
    print("Your current Account Balance is: ",Account_balance,".")
    print("Your Savings account minimum balance is: ",Minimum_balance,".")

    if Account_balance < Minimum_balance:
        Account_balance=Account_balance-10
        print("Your new Savings account balance is: ",Account_balance) 
    else:
        Account_balance=Account_balance*1.04
        print("Your new Savings account balance is: ",Account_balance)


elif Account_type == 'C':

    print("Welcome to Victor's Bank, Account Number: ",Account_number,". Here are the details to your Savings account: ")
    print()
    print("Your Account Type is: ",Account_type,"- for Checking account.")
    print("Your current Account Balance is: ",Account_balance,".")
    print("Your Checking account minimum balance is: ",Minimum_balance,".")

    if Account_balance >= Minimum_balance:
        if Account_balance >= Minimum_balance + 5000:
            Account_balance=Account_balance*1.05
            print("Your new Checking account balance is ",Account_balance)
        else:
            Account_balance=Account_balance*1.03
            print("Your new Checking acccount balance is ",Account_balance)
    else:
        print("Your new Checking account balance is ",Account_balance + 25)

print()
print("Thank You for using Victor's Bank, Account number",Account_number,"!")
print("Have a Lovely Day!")