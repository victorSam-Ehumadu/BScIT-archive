#include <iostream>
using namespace std;

int main() {

	char name;

	cout << "Enter a character in this list: r, R, V, T: ";
	cin >> name;

	switch (name) {
	case 'V': // If the input character is an 'V'...
		cout << "Hi Vivek"; // ...then print 'Hi Vivek'
		break;
	case 'r': // If the input character is an 'r'...
		cout << "Hi Rivash"; // ...then print 'Hi Rivash'
		break;
	case 'T': // If the input character is a 'T'...
		cout << "Hwzit Tristan...you Fool!"; // ...then print 'Hi Tristan, you fool'
		break;
	case 'R': // If the input character is an 'R'...
		cout << "Hi Ruvi"; // ...then print 'Hi Ruvi'
		break;
	default: // If the input character is invalid, then print 'invalid input'.
		cout << "invalid input"; // Prints invalid input
	}
	return 0;
}