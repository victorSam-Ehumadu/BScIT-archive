#include <iostream>
using namespace std;

float Calculator(float num1, float num2, char sign) {
    float result;

    switch (sign) {
    case '+':
        result = num1 + num2;
        break;
    case '-':
        result = num1 - num2;
        break;
    case 'x':
    case 'X':
    case '*':
        result = num1 * num2;
        break;
    case '/':
        if (num2 != 0) {
            result = num1 / num2;
        }
        else {
            cout << "Error: Division by zero is not allowed." << endl;
            return 0;
        }
        break;
    default:
        cout << "Error: Invalid operator." << endl;
        return 0;
    }
    return result;
}

int main() {
    float num1, num2;
    char sign;

    cout << "Enter your sum (e.g., 5 + 3): ";
    cin >> num1 >> sign >> num2;

    cout << "Answer is: " << Calculator(num1, num2, sign) << endl;

    return 0;
}