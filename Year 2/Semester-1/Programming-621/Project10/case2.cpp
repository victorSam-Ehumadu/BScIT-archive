#include <iostream>
using namespace std;

int main() {
    double num1, num2, result;
    char op;  // Renamed 'word' to 'op' for clarity

    cout << "Enter your sum: ";
    cin >> num1 >> op >> num2;

    switch (op) {
    case '+': result = num1 + num2; break;
    case '-': result = num1 - num2; break;
    case '*': result = num1 * num2; break;
    case '/':result = num1 / num2; break;
    default:
        cout << "Error: Invalid operator." << endl;
        return 0;
    }

    cout << "Answer is: " << result << endl;
    return 0;
}