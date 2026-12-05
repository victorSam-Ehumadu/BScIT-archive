import java.util.ArrayList;

public class Book {

    private String title;
    private String author;
    private String genre;
    private int yearPublished;
    private double price;

    // 1. Default constructor
    public Book() {
        this.title = "Unknown";
        this.author = "Unknown";
        this.genre = "Unknown";
        this.yearPublished = 0;
        this.price = 0.0;
    }

    // 2. Parameterised Constructor
    public Book(String title, String author, String genre, int yearPublished, double price) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.yearPublished = yearPublished;
        this.price = price;
    }

    // 3. Copy Constructor
    public Book(Book other) {
        if (other != null) {
            this.title = other.title;
            this.author = other.author;
            this.genre = other.genre;
            this.yearPublished = other.yearPublished;
            this.price = other.price;
        }
    }

    // 4-5. Getter and Setter method
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getYearPub() { return yearPublished; }
    public void setYearPub(int yearPublished) { this.yearPublished = yearPublished; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isSameAuthor(Book other) {
        if (other == null) return false;
        return this.author.equalsIgnoreCase(other.getAuthor());
    }

    // 6. Calculate the age of the book
    public int getBookAge() {
        return 2026 - this.yearPublished;
    }

    // 7. display
    public String toString() {
        return "Title: " + title + ", Author: " + author + ", Genre: " + genre +
        ", Year Published: " + yearPublished + ", Price: " + price;
    }

    public static void main(String[] args) {
        Book book1 = new Book("The Hobbit", "J.R.R.T", "Fantasy", 1937, 250.00);
        Book book2 = new Book("The Fellowship of the Ring", "J.R.R. Tolkien", "Fantasy", 1954, 300.00);

        Book book3 = new Book();
        book3.setTitle("Introduction to Algorithms");
        book3.setAuthor("Thomas H. Cormen");
        book3.setGenre("Computer Science");
        book3.setYearPub(2009);
        book3.setPrice(900.00);

        Book book4 = new Book(book1);

        ArrayList<Book> booklist = new ArrayList<>();
        booklist.add(book1);
        booklist.add(book2);
        booklist.add(book3);
        booklist.add(book4);

        System.out.println("--- Display All Books in Inventory ---");
        for (int i = 0; i < booklist.size(); i++) {
            System.out.println(booklist.get(i).toString());
        }
    }
}

