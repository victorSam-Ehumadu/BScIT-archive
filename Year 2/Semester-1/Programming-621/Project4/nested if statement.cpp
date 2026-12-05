#include <iostream>
using namespace std;

int main() {
	int n = 47;

	if (n > 0) {
		if (n % 2 == 0) { // The % sign means modulus. This gives the remainder of the division.
			cout << "Positive and even number.";
		}

		else {
			cout << "Positive and odd numder.";
		}
	}
	else if (n == 0) {
		cout << "The number is Zero.";
	}
	else {
		cout << "The number is negative.";
	}
	return 0;
}