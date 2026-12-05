import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;

/**
 * Main Application Class: CampusEventSystem
 * This class handles the console-based UI, user roles, input validation, 
 * and persistent data management for the Richfield Event System.
 */
public class CampusEventSystem {
    // Shared list to store all events created in the system
    private static List<Event> events = new ArrayList<>();
    // Global scanner for user input
    private static Scanner scanner = new Scanner(System.in);
    // Name of the text file used for data persistence
    private static final String FILE_NAME = "events.txt";

    public static void main(String[] args) {
        // Load existing data from the text file into memory at program startup
        loadData(); 
        
        System.out.println("\nRICHFIELD CAMPUS EVENT MANAGEMENT SYSTEM");

        // Primary application loop
        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("Select Role: ");
            System.out.println("1. Staff\n2. Student\n3. Exit");
            String choice = scanner.nextLine();

            // Direct the user to the appropriate portal based on their role selection
            if (choice.equals("1")) {
                staffMenu();
            } else if (choice.equals("2")) {
                studentMenu();
            } else if (choice.equals("3")) {
                // Save all current session data before the program terminates
                saveData(); 
                System.out.println("System closed. Data saved.");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Portal for Staff Users
     * Contains administrative functions like creating, updating, and deleting events.
     */
    private static void staffMenu() {
        while (true) {
            System.out.println("\n--- STAFF PORTAL ---");
            System.out.println("1. Create Event\n2. Update Event\n3. Cancel Event\n4. View All Events\n5. Logout");
            String choice = scanner.nextLine();
            if (choice.equals("5")) break;

            switch (choice) {
                case "1": createEvent(); break;
                case "2": updateEvent(); break;
                case "3": deleteEvent(); break;
                case "4": viewEvents(); break;
            }
        }
    }

    /**
     * Portal for Student Users
     * Allows students to browse, register for, or search for events.
     */
    private static void studentMenu() {
        System.out.print("Enter Student ID: ");
        String sId = scanner.nextLine();

        while (true) {
            System.out.println("\n--- STUDENT PORTAL ---");
            System.out.println("1. View Available Events\n2. Register (by ID)\n3. Cancel Registration\n4. Search Events\n5. Logout");
            String choice = scanner.nextLine();
            if (choice.equals("5")) break;

            switch (choice) {
                case "1": viewEvents(); break;
                case "2": register(sId); break;
                case "3": cancel(sId); break;
                case "4": search(); break;
            }
        }
    }

    /**
     * Handles student registration for a specific event by ID
     */
    private static void register(String sId) {
        try {
            System.out.print("Enter Event ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            Event e = findEvent(id);
            if (e != null) {
                System.out.println(e.registerStudent(sId));
            } else {
                System.out.println("Error: Event not found.");
            }
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    /**
     * Allows a student to withdraw their registration or waitlist entry
     */
    private static void cancel(String sId) {
        try {
            System.out.print("Enter Event ID to cancel: ");
            int id = Integer.parseInt(scanner.nextLine());
            Event e = findEvent(id);
            if (e != null) {
                e.cancelRegistration(sId);
                System.out.println("Cancellation processed.");
            }
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    /**
     * Search functionality for finding events by partial name match or exact date
     */
    private static void search() {
        System.out.println("Search by:");
        System.out.println("1. Event Name\n2. Event Date");
        String opt = scanner.nextLine();
        System.out.print("Enter search term: ");
        String term = scanner.nextLine().toLowerCase();

        for (Event e : events) {
            if (opt.equals("1") && e.getEventName().toLowerCase().contains(term)) {
                System.out.println(e);
            } else if (opt.equals("2") && e.getEventDate().contains(term)) {
                System.out.println(e);
            }
        }
    }

    /**
     * Displays all scheduled events sorted by name
     */
    private static void viewEvents() {
        if (events.isEmpty()) {
            System.out.println("No events scheduled.");
            return;
        }

        System.out.println("\n--- ALL EVENTS ---");
        // Sort the list alphabetically by event name before displaying
        events.sort(Comparator.comparing(Event::getEventName));
        for (Event e : events) System.out.println(e);
    }

    /**
     * Administrative function to create and validate a new event object
     */
    private static void createEvent() {
        try {
            System.out.print("Event ID: "); 
            int id = Integer.parseInt(scanner.nextLine());
            
            // Validate that the Event ID is unique
            if (findEvent(id) != null) {
                System.out.println("Error: Event ID already exists.");
                return;
            }

            System.out.print("Name: "); 
            String name = scanner.nextLine();

            // Loop to ensure the date is provided in the correct format
            String date;
            while (true) {
                System.out.print("Date (dd/mm/yyyy): ");
                date = scanner.nextLine();
                if (isValidDate(date)) {
                    break;
                } else {
                    System.out.println("Invalid format! Please use dd/mm/yyyy (e.g., 25/12/2026).");
                }
            }

            System.out.print("Time (HH:mm): "); 
            String time = scanner.nextLine();
            
            System.out.print("Location: "); 
            String loc = scanner.nextLine();
            
            System.out.print("Max Participants: "); 
            int max = Integer.parseInt(scanner.nextLine());

            // Check for empty fields and valid numeric ranges
            if (name.isEmpty() || loc.isEmpty() || max <= 0) {
                throw new Exception("Fields cannot be empty and participants must be positive.");
            }

            // Create and add the new event to the list
            events.add(new Event(id, name, date, time, loc, max));
            System.out.println("Event successfully created.");
            
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number for ID and Participants.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage()); 
        }
    }

    /**
     * Allows staff to modify specific details of an existing event
     */
    private static void updateEvent() {
        try {
            if (events.isEmpty()) {
                System.out.println("No events available to update.");
                return;
            }
            
            viewEvents();

            System.out.print("\nEnter Event ID to update: ");
            int id = Integer.parseInt(scanner.nextLine());
            Event e = findEvent(id);

            if (e != null) {
                boolean updating = true;
                while (updating) {
                    System.out.println("\nEditing Event: " + e.getEventName());
                    System.out.println("1. Event Name\n2. Event Date\n3. Event Time\n4. Location\n5. Max Participants\n6. Finish");
                    System.out.print("Choice: ");
                    String partChoice = scanner.nextLine();

                    switch (partChoice) {
                        case "1":
                            System.out.print("New Name: ");
                            e.setEventName(scanner.nextLine());
                            break;
                        case "2":
                            System.out.print("New Date: ");
                            e.setEventDate(scanner.nextLine());
                            break;
                        case "3":
                            System.out.print("New Time: ");
                            e.setEventTime(scanner.nextLine());
                            break;
                        case "4":
                            System.out.print("New Location: ");
                            e.setLocation(scanner.nextLine());
                            break;
                        case "5":
                            System.out.print("New Capacity: ");
                            e.setMaxParticipants(Integer.parseInt(scanner.nextLine()));
                            break;
                        case "6":
                            updating = false;
                            break;
                        default:
                            System.out.println("Invalid selection.");
                    }
                }
                System.out.println("Update complete.");
            } else {
                System.out.println("Error: Event not found.");
            }
        } catch (Exception ex) {
            System.out.println("Error: Invalid numeric input.");
        }
    }

    /**
     * Removes an event from the system using its unique ID
     */
    private static void deleteEvent() {
        if (events.isEmpty()) {
            System.out.println("No events available to cancel.");
            return;
        }

        viewEvents();
        System.out.print("\nEnter Event ID to cancel: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            Event eventToCancel = findEvent(id);
            
            if (eventToCancel != null) {
                events.remove(eventToCancel);
                System.out.println("Success: Event cancelled.");
            } else {
                System.out.println("Error: Event ID does not exist."); 
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number."); 
        }
    }

    /**
     * Utility method to find an event object in the list by ID
     */
    private static Event findEvent(int id) {
        for (Event e : events) if (e.getEventId() == id) return e;
        return null;
    }

    /**
     * Validates date format using SimpleDateFormat to prevent illegal dates
     */
    private static boolean isValidDate(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false); 
        try {
            sdf.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * Persistence: Writes all memory data to the text file using a pipe delimiter
     */
    private static void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Event e : events) {
                writer.println(e.getEventId() + "|" + 
                               e.getEventName() + "|" + 
                               e.getEventDate() + "|" + 
                               e.getEventTime() + "|" + 
                               e.getLocation() + "|" + 
                               e.getMaxParticipants());
            }
        } catch (IOException e) {
            System.out.println("Error saving to file.");
        }
    }

    /**
     * Persistence: Reads data from the text file and reconstructs Event objects
     */
    private static void loadData() {
        File f = new File(FILE_NAME);
        if (!f.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    events.add(new Event(
                        Integer.parseInt(parts[0]),
                        parts[1], parts[2], parts[3], parts[4],
                        Integer.parseInt(parts[5])
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading existing data.");
        }
    }
}

/**
 * Event Class
 * Represents a campus event. Implements Serializable for data storage.
 * Manages participant lists and the waitlist logic.
 */
class Event implements Serializable {
    private int eventId;
    private String eventName;
    private String eventDate;
    private String eventTime;
    private String location;
    private int maxParticipants;
    private List<String> participants;
    private Queue<String> waitlist;

    public Event(int eventId, String eventName, String eventDate, String eventTime, String location, int maxParticipants) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.location = location;
        this.maxParticipants = maxParticipants;
        this.participants = new ArrayList<>();
        this.waitlist = new LinkedList<>(); 
    }

    // Accessor methods (Getters)
    public int getEventId() { return eventId; }
    public String getEventName() { return eventName; }
    public String getEventDate() { return eventDate; }
    public String getEventTime() { return eventTime; }
    public String getLocation() { return location; }
    public int getMaxParticipants() { return maxParticipants; }

    // Mutator methods (Setters)
    public void setEventName(String eventName) { this.eventName = eventName; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }
    public void setEventTime(String eventTime) { this.eventTime = eventTime; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }
    public void setLocation(String location) { this.location = location; }

    /**
     * Logic for student registration, including waitlist placement if capacity is reached
     */
    public synchronized String registerStudent(String studentId) {
        if (participants.contains(studentId) || waitlist.contains(studentId)) {
            return "You have already registered for this event!";
        }
        if (participants.size() < maxParticipants) {
            participants.add(studentId);
            return "Registered successfully.";
        } else {
            waitlist.add(studentId);
            return "Event full. Added to waitlist.";
        }
    }

    /**
     * Removes a student and automatically promotes the next student from the waitlist
     */
    public synchronized void cancelRegistration(String studentId) {
        if (participants.remove(studentId)) {
            promoteFromWaitlist(); 
        } else {
            waitlist.remove(studentId);
        }
    }

    /**
     * Promotion logic handled in a background thread to simulate automated processing
     */
    private void promoteFromWaitlist() {
        if (!waitlist.isEmpty()) {
            String nextStudent = waitlist.poll();
            participants.add(nextStudent);
            new Thread(() -> {
                System.out.println("\n[SYSTEM] Student " + nextStudent + " has been promoted from the waitlist."); 
            }).start();
        }
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Date: %s | Time: %s | Location: %s | Registered: %d/%d | Waitlist: %d",
                eventId, eventName, eventDate, eventTime, location, participants.size(), maxParticipants, waitlist.size());
    }
}

/**
 * User Role Hierarchy
 */
abstract class User {
    protected String role;
    public User(String role) { this.role = role; }
    public String getRole() { return role; }
}

class Staff extends User {
    public Staff() { super("Staff"); }
}

class Student extends User {
    public Student() { super("Student"); }
}