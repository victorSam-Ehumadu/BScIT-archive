#include <iostream>
using namespace std;

int main(){
int arr[10] = { 1,2,3,4,5,6,7,8,9,10 };

for (int i = 0; i < 10; i++) {
	cout << "Number " << i << " is " << arr[i];
	cout << endl;
}

cout << endl << endl;
arr[0] = 100;
arr[1] = 100;
arr[2] = 100;

for (int i = 0; i < 10; i++) {
	cout << "Number " << i << " is " << arr[i];
	cout << endl;
}
cout << endl << endl;

return 0;
}
