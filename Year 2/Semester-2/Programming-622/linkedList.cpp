/*#include <iostream>
using namespace std;

struct Node {
    int data;
    Node* next;
};

class LinkedList {
private:
    Node* head;

public: 
    LinkedList() {
        head = NULL;
    }

    void InsertAtBeginning(int value) {
        Node* newNode = new Node;
        newNode->data = value;
        newNode->next = head;
        head = newNode;
    }

    void InsertAtEnd(int value) {
        Node* newNode = new Node;
        newNode->data = value;
        newNode->next = NULL;

        if (head == NULL) {
            head = newNode;
        }
        else {
            Node* temp = head;
            while (temp->next != NULL) {
                temp = temp->next;
            }
            temp->next = newNode;
        }
    }

    bool deleteNode(int value) {
        if (head == NULL) return false;
        
        // if head node needs to be deleted
        if (head->data == value) {
            Node* temp = head;
            head = head->next;
            delete temp;
            return true;
        }
        
        // search for node to delete
        Node* current = head;
        while (current->next != NULL) {
            if (current->next->data == value) {
                Node* temp = current->next;
                current->next = current->next->next;
                delete temp;
                return true;
            }
            current = current->next;
        }
        return false;
    }

    void display() {
        if (head == NULL) {
            cout << "List is empty" << endl;
            return;
        }

        Node* temp = head;
        while (temp != NULL) {
            cout << temp->data << " -> ";
            temp = temp->next;
        }
        cout << "NULL" << endl;
    }

    int search(int value) {
        Node* temp = head;
        int position = 1;
        while (temp != nullptr) {
            if (temp->data == value) {
                return position;
            }
            temp = temp->next;
            position++;
        }
        return -1;
    }

    bool updateNode(int oldValue, int newValue) {
        Node* temp = head;
        while (temp != nullptr) {
            if (temp->data == oldValue) {
                temp->data = newValue;
                return true;
            }
            temp = temp->next;
        }
        return false;
    }
};

int main() {
    LinkedList list;
    int beginValue, endValue, delValue, posValue, oldValue, newValue, x;
    
    cout << "What value do you want to insert at the beginning? ";
    cin >> beginValue;
    list.InsertAtBeginning(beginValue);
    
    cout << "What value do you want to insert at the end? ";
    cin >> endValue;
    list.InsertAtEnd(endValue);
    
    cout << "What value do you want to insert at the end? ";
    cin >> endValue;
    list.InsertAtEnd(endValue);
    
    cout << "What value do you want to insert at the end? ";
    cin >> endValue;
    list.InsertAtEnd(endValue);

    list.display();
    
    
    cout << "What value do you want to insert at the beginning? ";
    cin >> beginValue;
    list.InsertAtBeginning(beginValue);

    list.display();
    
    cout << "What value do you want to delete? ";
    cin >> delValue;
    if (list.deleteNode(delValue)) {
        cout << "Node deleted successfully!" << endl;
    } else {
        cout << "Node not found!" << endl;
    }
    list.display();
    
    cout << "What value's position do you want to search for? ";
    cin >> posValue;
    int pos = list.search(posValue);
    if (pos != -1) {
        cout << "Value found at position " << pos << endl;
    }
    else {
        cout << "Value not found" << endl;
    }
    
    cout << "How many values do you want to update? ";
    cin >> x;
    
    for (int i = 0; i < x; i++) {
        cout << "What value do you want to update? ";
        cin >> oldValue;
        cout << "What is the new value? ";
        cin >> newValue;
        
        if (list.updateNode(oldValue, newValue)) {
            cout << "Update successful!" << endl;
            list.display();
        }
        else {
            cout << "Update failed - " << oldValue << " not found!" << endl;
        }
    }

    return 0;
}
*/

#include <iostream>
#include <string>
#include <cctype>
using namespace std;

struct Student {
    int id;
    string name;
    char grade;
    Student* next;
};

class StudentList {
    private:
        Student* head;

    public:
        StudentList() {
            head = NULL;
        }

        // implement the functions here
        
        // function to add students
        void addStudent(int id, string name, char grade) {

            Student* newStu = new Student;

            newStu->id = id;
            newStu->name = name;
            newStu->grade = grade;
            newStu->next = NULL;

            if (head == NULL) {
                head = newStu;
            } else {
                Student* temp = head;
                while (temp->next != NULL){
                    temp = temp->next;
                }

                temp->next = newStu;
            }
            
            cout << "Student(s) added successfully!" << endl;
        }

        void removeStudent(int id) {
            // incase student list is empty
            if (head == NULL) {
                cout << "Student list is empty!" << endl;
                return;
            }

            // incase first node is being removed
            if (head->id == id) {
                Student* temp = head;
                head = head->next;
                delete temp;
                cout << "Student with ID " << id << " removed successfully!" << endl;
            }

            Student* current = head;
            while (current->next != NULL) {

                if(current->next->id == id) {
                    Student* temp = current->next;
                    current->next = current->next->next;
                    delete temp;
                    cout << "Student with ID " << id << " removed successfully!" << endl;
                    return;
                }

                current = current->next;
            }

            // studend wasn't found!
            cout << "Student with ID " << id << " not found!" << endl;

        }

        void displayAllStudents() {

            if (head == NULL) {
                cout << "There are no students in student list!" << endl;
                return;
            }

            Student* temp = head;
            cout << "Student ID" << "|" << "Student Name" << " | " << "Student Grade" << endl;
            while (temp != NULL) {
                cout << temp->id << " | " << temp->name << " | " << temp->grade << endl;
                temp = temp->next;
            }

            cout << "NULL" << endl;

        }

        Student* searchStudent(int id) {
            Student* temp = head;

            while (temp != NULL) {
                if (temp->id == id) {
                    cout << "Student found!" << endl;
                    return temp;
                }
                temp = temp->next;
            }

            return NULL;
        }

        bool updateGrade(int id, char newGrade) {
            Student* temp = head;

            while (temp != NULL) {
                if (temp->id == id){
                    temp->grade = newGrade;
                    return true;
                }
                temp = temp->next;
            }

            return false;
        }

        void displayStudentsByGrade(char grade) {
            Student* temp = head;
            bool found = false;

            while (temp != NULL) {
                if (temp->grade == grade) {
                    cout << temp->id << " - " << temp->name << " - " << temp->grade << endl;
                    found = true;
                }

                temp = temp->next;
            }

            if (!found) {
                cout << "No student with grade " << grade << " found!" << endl;
            }
        }

        int countStudents() {

            Student* temp = head;
            int count = 0;

            while (temp != NULL) {
                count ++;
                temp = temp->next;
            }

            return count;
        }

};

int main() {
    StudentList list;
    int choice, id;
    string name;
    char grade;

    while(true) {
        cout << "\n==== Student Management System ====" << endl;
        cout << "1. Add Student" << endl;
        cout << "2. Delete Student" << endl;
        cout << "3. Display All Students" << endl;
        cout << "4. Search Student" << endl;
        cout << "5. Update Grade" << endl;
        cout << "6. Display by Grade" << endl;
        cout << "7. Count Students" << endl;
        cout << "8. Exit!" << endl;

        cout << "Enter choice (1-8): ";
        cin >> choice;

        switch(choice) {
            case 1:
                cout << "Enter Student's ID: ";
                cin >> id;

                cout << "Enter Student's Name: ";
                cin.ignore();
                getline(cin, name);

                cout << "Enter Student's Grade (A/B/C/D/F): ";
                cin >> grade;
                grade = toupper(grade);

                if ( grade == 'A' || grade == 'B' || grade == 'C' || grade == 'D' || grade == 'F' ) {
                    list.addStudent(id, name, grade);
                } else {
                    cout << "Invaid grade! Please enter correct grade ranking." << endl;
                }
                break;
            
            case 2:
                if (list.countStudents() == 0) {
                    cout << "No students to remove" << endl;
                } else {
                    cout << "Enter Student's ID to remove: ";
                    cin >> id;
                    list.removeStudent(id);
                }
                break;

            case 3:
                cout << "\n===List of all existing Students!===" << endl;
                list.displayAllStudents();
                break;

            case 4:
                if (list.countStudents() == 0) {
                    cout << "No students to search!" << endl;
                } else {
                    cout << "Enter Student ID to search: ";
                    cin >> id;
                    Student* foundStudent = list.searchStudent(id);
                    
                    if (foundStudent != NULL) {
                        cout << "\nStudent Found:" << endl;
                        cout << "ID: " << foundStudent->id << endl;
                        cout << "Name: " << foundStudent->name << endl;
                        cout << "Grade: " << foundStudent->grade << endl;
                    } else {
                        cout << "Student with ID " << id << " not found!" << endl;
                    }
                }
                break;

            case 5:
                if (list.countStudents() == 0) {
                    cout << "No students to update!" << endl;
                } else {
                    cout << "Enter Student ID to update: ";
                    cin >> id;
                    cout << "Enter new grade (A/B/C/D/F): ";
                    cin >> grade;
                    grade = toupper(grade);
                    
                    if (grade == 'A' || grade == 'B' || grade == 'C' || grade == 'D' || grade == 'F') {
                        if (list.updateGrade(id, grade)) {
                            cout << "Grade updated successfully!" << endl;
                        } else {
                            cout << "Student not found!" << endl;
                        }
                    } else {
                        cout << "Invalid grade!" << endl;
                    }
                }
                break;

            case 6:
                if (list.countStudents() == 0) {
                    cout << "No students to display!" << endl;
                } else {
                    cout << "Enter grade to display (A/B/C/D/F): ";
                    cin >> grade;
                    grade = toupper(grade);
                    
                    if (grade == 'A' || grade == 'B' || grade == 'C' || grade == 'D' || grade == 'F') {
                        list.displayStudentsByGrade(grade);
                    } else {
                        cout << "Invalid grade!" << endl;
                    }
                }
                break;

            case 7:
                cout << "Total students: " << list.countStudents() << endl;
                break;

            case 8:
                char confirm;
                cout << "Are you sure you want to exit? (Y/N): ";
                cin >> confirm;
                
                if (toupper(confirm) == 'Y') {
                    cout << "Thank you for using Student Management System!" << endl;
                    return 0;
                } else {
                    cout << "Returning to main menu..." << endl;
                }
                break;

            default:
                cout << "Invalid choice!" << endl;
        }
        
        cout << "\nPress Enter to continue...";
        cin.ignore();
        cin.get();
    }
    
    return 0;
}