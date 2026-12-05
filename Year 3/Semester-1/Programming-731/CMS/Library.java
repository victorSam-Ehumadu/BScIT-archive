class Book {
    String title;
    String author;
    Double price;

    Book(String Title, String Author, Double Price){
        this.title = Title;
        this.author = Author;
        this.price = Price;
    }

    void displayInfo() {
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("Price: " + price + "\n");
    }
}



public class Library {
    public static void main(String[] args) {
        System.out.println("Available Books:\n");
        Book book1 = new Book("Niggas in Paris", "Niggalicious", 70000.50);
        book1.displayInfo();

        Book book2 = new Book("Gay Niggas from out of space", "Niggalicious the 2nd", 676767.67);
        book2.displayInfo();
    }
}
