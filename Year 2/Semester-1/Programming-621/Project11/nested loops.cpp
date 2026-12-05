

/*int main() {

	double currentShare, numsharesSold, sharePurchasePrice, sharesSellingPrice;
		const service_charge = 0.015;

		cout << "Number of Shares Sold: ";
		cin >> numsharesSold;

		cout << "What is the purchase price of the shares: ";
		cin >> sharePurchasePrice;

		cout << "What is the selling price of the shares: ";
		cin >> sharesSellingPrice;

		originalInvestment = numsharesSold * sharePurchasePrice;
		
}*/



/*int main() {

	double curBal, accNum, newBal;

	char acctype;
	 
	const float servicesfeeS = 10, servicefeeC = 25, minBal = 1000, intS = 0.04, intC1 = 0.03, intC2 = 0.05;

	cout << "What is your account number :";
	cin >> accNum;

	cout << "What type of account do you have (S or C): ";
	cin >> acctype;

	cout << "What is your current balance in your account: ";
	cin >> curBal;

	if (acctype == 'S') {
		if (curBal >= minBal) {
			newBal = curBal + (curBal * intS);
		}

		cout << "Your new balance is:" << newBal;
	}

	
}*/

#include <iostream>
using namespace std;

int main() {

	int i = 6; 

	for (int row = 0; row < i; row++) {
		for (int col = 0; col < row; col++) {
			cout << "*";
		}
		cout << endl;
	}

}