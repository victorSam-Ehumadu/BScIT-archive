#include <iostream>
#include <fstream>
using namespace std;

int main() {
    int numCustomers;
    double totalBill = 0;
    ofstream receipt("receipt.txt");
    if (!receipt) {
      cout << "Error creating file.\n";
      return 1;
    }

    // Display menu categories
    cout << "===== MENU CATEGORIES =====" << endl;
    cout << "1. Beverages\n2. Meals\n3. Desserts\n";
    cout << "----------------------------\n";

    cout << "Enter number of customers placing an order: ";
    cin >> numCustomers;

    // Loop through each customer
    for (int i = 1; i <= numCustomers; i++) {
        int category, item;
        double price = 0;

        cout << "\nCustomer #" << i << endl;
        cout << "Choose a category (1-Beverages, 2-Meals, 3-Desserts): ";
        cin >> category;

        switch (category) {
            case 1: // Beverages
                cout << "Choose a beverage:\n";
                cout << "1. Water (R10)\n2. Soda (R15)\n3. Juice (R20)\n";
                cin >> item;
                switch (item) {
                    case 1: price = 10; break;
                    case 2: price = 15; break;
                    case 3: price = 20; break;
                    default: cout << "Invalid item.\n"; continue;
                }
                break;

            case 2: // Meals
                cout << "Choose a meal:\n";
                cout << "1. Burger (R50)\n2. Pizza (R80)\n3. Pasta (R60)\n";
                cin >> item;
                switch (item) {
                    case 1: price = 50; break;
                    case 2: price = 80; break;
                    case 3: price = 60; break;
                    default: cout << "Invalid item.\n"; continue;
                }
                break;

            case 3: // Desserts
                cout << "Choose a dessert:\n";
                cout << "1. Ice Cream (R25)\n2. Cake (R30)\n3. Pudding (R35)\n";
                cin >> item;
                switch (item) {
                    case 1: price = 25; break;
                    case 2: price = 30; break;
                    case 3: price = 35; break;
                    default: cout << "Invalid item.\n"; continue;
                }
                break;

            default:
                cout << "Invalid category.\n";
                continue;
        }

        cout << "Item Price: R" << price << endl;
        receipt << "Customer #" << i << " - R" << price << endl;
        totalBill += price;
    }

    // Display and save total bill
    cout << "\n===== TOTAL BILL =====" << endl;
    cout << "R" << totalBill << endl;

    receipt << "\n===== TOTAL BILL =====\nR" << totalBill << endl;
    receipt.close();

    cout << "\nReceipt has been saved to 'receipt.txt'.\n";

    return 0;
}