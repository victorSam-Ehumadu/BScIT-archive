#include <iostream>
using namespace std;

struct Node {
    int id;
    Node* next;
    Node(int val = 0) : id(val), next(nullptr) {}
};

class Numbers {
private:
    Node* header;
    
    // Helper function for recursive reverse printing
    void printReverseHelper(Node* node) const {
        if (node == nullptr) {
            return;
        }
        printReverseHelper(node->next);  // Recursively go to the end
        cout << node->id;                // Print on the way back
        if (node != header->next) {      // Don't print arrow after last element
            cout << " -> ";
        }
    }
    
public:
    // constructor
    Numbers() {
        header = new Node();
    }
    
    // destructor
    ~Numbers() {
        clear();
        delete header;
    }
    
    // a. Return the size of the linked list
    int size() const {
        int count = 0;
        Node* current = header->next;
        
        while (current != nullptr) {
            count++;
            current = current->next;
        }
        return count;
    }
    
    // b. Print the linked list
    void print() const {
        if (header->next == nullptr) {
            cout << "List is empty" << endl;
            return;
        }
        
        Node* current = header->next;
        cout << "Linked List: ";
        while (current != nullptr) {
            cout << current->id;
            if (current->next != nullptr) {
                cout << " -> ";
            }
            current = current->next;
        }
        cout << endl;
    }
    
    // b.2 Print the linked list in reverse order
    void printReverse() const {
        if (header->next == nullptr) {
            cout << "List is empty" << endl;
            return;
        }
        
        cout << "Linked List (Reverse): ";
        printReverseHelper(header->next);
        cout << endl;
    }
    
    // c. Test if a value id is contained in the linked list
    bool contains(int id) const {
        Node* current = header->next;
        
        while (current != nullptr) {
            if (current->id == id) {
                return true;
            }
            current = current->next;
        }
        return false;
    }
    
    // d. Add a value id if it is not already contained in the linked list
    void add(int id) {
        if (contains(id)) {
            cout << "Value " << id << " already exists in the list." << endl;
            return;
        }
        
        Node* current = header;
        while (current->next != nullptr) {
            current = current->next;
        }
        
        current->next = new Node(id);
        cout << "Added value: " << id << endl;
    }
    
    // e. Remove a value id if it is contained in the linked list
    void remove(int id) {
        if (!contains(id)) {
            cout << "Value " << id << " not found in the list." << endl;
            return;
        }
        
        Node* prev = header;
        Node* current = header->next;
        
        while (current != nullptr) {
            if (current->id == id) {
                prev->next = current->next;
                delete current;
                cout << "Removed value: " << id << endl;
                return;
            }
            prev = current;
            current = current->next;
        }
    }
    
    // Clear the list
    void clear() {
        Node* current = header->next;
        while (current != nullptr) {
            Node* temp = current;
            current = current->next;
            delete temp;
        }
        header->next = nullptr;
    }
    
    // Check if list is empty
    bool isEmpty() const {
        return header->next == nullptr;
    }
};

// Example usage
int main() {
    Numbers list;
    
    // Display the size of the list
    cout << "Initial size: " << list.size() << endl;
    
    // Print the linked list
    list.print();
    
    // Test adding values
    list.add(10);
    list.add(20);
    list.add(30);
    list.add(20); // Should show duplicate message
    
    cout << "Size after additions: " << list.size() << endl;
    list.print();
    
    // Test reverse print
    list.printReverse();
    
    // Test contains method
    cout << "Contains 20: " << (list.contains(20) ? "Yes" : "No") << endl;
    cout << "Contains 40: " << (list.contains(40) ? "Yes" : "No") << endl;
    
    // Test removal
    list.remove(20);
    list.remove(40); // Should show not found message
    
    cout << "Size after removals: " << list.size() << endl;
    list.print();
    
    // Test reverse print after removal
    list.printReverse();
    
    // Test clear method
    list.clear();
    cout << "Size after clear: " << list.size() << endl;
    list.print();
    
    return 0;
}