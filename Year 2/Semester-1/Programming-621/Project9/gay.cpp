#include <iostream>
using namespace std;

    int main() {
        double payRate, hoursPerWeek, grossIncome, netIncome;
        double clothesExpense, schoolSupplies, savingsBonds, parentsContribution;

        
        const double TAX_RATE = 0.14;
        const double CLOTHES_PERCENT = 0.10;
        const double SCHOOL_SUPPLIES_PERCENT = 0.01;
        const double SAVINGS_BOND_PERCENT = 0.25;
        const double PARENTS_MATCH = 0.50;

       
        cout << "Enter your hourly pay rate: ";
        cin >> payRate;
        cout << "Enter the number of hours you worked per week: ";
        cin >> hoursPerWeek;

        
        grossIncome = payRate * hoursPerWeek * 5; 
        netIncome = grossIncome * (1 - TAX_RATE);

        
        clothesExpense = netIncome * CLOTHES_PERCENT;
        schoolSupplies = netIncome * SCHOOL_SUPPLIES_PERCENT;

        double remainingAfterExpenses = netIncome - (clothesExpense + schoolSupplies);
        savingsBonds = remainingAfterExpenses * SAVINGS_BOND_PERCENT;
        parentsContribution = savingsBonds * PARENTS_MATCH;

        cout << "\nIncome before taxes: $" << grossIncome << endl;
        cout << "Income after taxes: $" << netIncome << endl;
        cout << "Money spent on clothes and accessories: $" << clothesExpense << endl;
        cout << "Money spent on school supplies: $" << schoolSupplies << endl;
        cout << "Money spent on savings bonds: $" << savingsBonds << endl;
        cout << "Parents' contribution to savings bonds: $" << parentsContribution << endl;

        return 0;
    }



