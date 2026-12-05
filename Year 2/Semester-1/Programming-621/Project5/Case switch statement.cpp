#include <iostream>
using namespace std;

int main() {
	char c = 'B';
	switch (c) {
	case 'A': // If the input character is an A, then print 'A+'
		cout << "A+";
		break;
	case 'B': // If the input character is a B, then print 'B+'
		cout << "B+";
		break;
	default: // If the input character is invalid, then print 'invalid input'.
		cout << "invalid input"; // Prints invalid input'
	}
	return 0;
}