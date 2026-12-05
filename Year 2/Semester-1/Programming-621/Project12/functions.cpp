/*#include <iostream>, <cmath>

using namespace std;

void myfunc() {
	cout << "I just got executed!";
}

int main() {

	myfunc();
	return 0;
}*/

/*#include <iostream>, <cmath>

using namespace std;

int myFunc(int x) {

	return 5 + x;
}

int main() {
	cout << "The sum is: " << myFunc(3);
	return 0;
}*/

#include <iostream>
using namespace std;


void printFibonacci(int n) {
    int a = 0, b = 1, next;

    cout << "Fibonacci Sequence up to " << n << " terms:\n";

    for (int i = 0; i < n; i++) {
        cout << a << " ";
        next = a + b;
        a = b;
        b = next;
    }
    cout << endl;
}

int main() {
    int terms;

    cout << "Enter number of terms: ";
    cin >> terms;

    printFibonacci(terms);

    return 0;
}