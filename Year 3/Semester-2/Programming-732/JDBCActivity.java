import java.sql.*;

public class JDBCActivity {

    // Database credentials for your MySQL Workbench setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/university_db";
    private static final String USER = "root";
    private static final String PASS = "victor_mysql.27";

    // CREATE (INSERT A STUDENT)
    public static void insertStudent(int id, String name, String course, Double mark){

        // SQL String
        String insertSQL = "INSERT INTO Students (id, name, course, mark) VALUES (?, ?, ?, ?)";

        // Connection and prepared statement
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); 
        PreparedStatement ps = conn.prepareStatement(insertSQL)) {

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, course);
            ps.setDouble(4, mark);

            int rowsAffected = ps.executeUpdate();
            System.out.println("Insert Successful! Rows affected: " + rowsAffected);

        } catch (SQLException e) {

            e.printStackTrace();

        }
        
    }

    // READ (SELECT A STUDENT)
    public static void selectStudent(){

        String readSQL = "SELECT * FROM Students";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); 
        Statement stmt = conn.createStatement(); 
        ResultSet rs = stmt.executeQuery(readSQL)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String course = rs.getString("course");
                Double mark = rs.getDouble("Mark");
            
                System.out.printf("ID: %d | Name: %s | Course: %s | Mark: %.2f%n", id, name, course, mark);

            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateStudentMark() {

        String updateSQL = "UPDATE Students SET mark = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); 
        PreparedStatement ps = conn.prepareStatement(updateSQL)) {

            ps.setDouble(1, 97.00);
            ps.setInt(2, 1);

            int rowsAffected = ps.executeUpdate();
            System.out.println("Update successfull. Rows affected: " + rowsAffected);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteStudent(){

        String deleteSQL = "DELETE FROM Students WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS); 
        PreparedStatement ps = conn.prepareStatement(deleteSQL)) {

            ps.setInt(1, 2);

            int rowsAffected = ps.executeUpdate();
            System.out.println("Delete successful! Rows affected: " + rowsAffected);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        insertStudent(1, "Victor", "BSCIT", 87.00);
        insertStudent(2, "Thrishen", "BSCIT", 89.00);
        insertStudent(3, "Nabihah", "BSCIT", 79.00);
        insertStudent(4, "Elijah", "BSCIT", 80.00);

        // Now test the other methods!
        selectStudent();
        updateStudentMark();
        deleteStudent();
        
        System.out.println("\n--- After Update and Delete ---");
        selectStudent(); // Run this again to see Victor's new mark and see that Thrishen is gone
    }

}