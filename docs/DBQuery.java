import java.sql.*;

public class DBQuery {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/Parent_School_System_db";
        String user = "postgres";
        String password = "Games243";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("--- DB Query Output ---");
            System.out.println("Connection successful!");

            // Query users
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, email, password, role, phonenumber FROM users")) {
                System.out.println("\n--- Users Table ---");
                while (rs.next()) {
                    System.out.printf("ID: %d | Name: %s | Email: %s | Pass: %s | Role: %s | Phone: %s\n",
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getString("phonenumber"));
                }
            } catch (Exception e) {
                System.out.println("Error querying users: " + e.getMessage());
            }

            // Query parents
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, firstname, lastname, email, phonenumber FROM parents")) {
                System.out.println("\n--- Parents Table ---");
                while (rs.next()) {
                    System.out.printf("ID: %d | Name: %s %s | Email: %s | Phone: %s\n",
                            rs.getInt("id"),
                            rs.getString("firstname"),
                            rs.getString("lastname"),
                            rs.getString("email"),
                            rs.getString("phonenumber"));
                }
            } catch (Exception e) {
                System.out.println("Error querying parents: " + e.getMessage());
            }

            // Query students
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, firstname, lastname, email, phonenumber, parent_id FROM students")) {
                System.out.println("\n--- Students Table ---");
                while (rs.next()) {
                    System.out.printf("ID: %d | Name: %s %s | Email: %s | Phone: %s | Parent ID: %d\n",
                            rs.getInt("id"),
                            rs.getString("firstname"),
                            rs.getString("lastname"),
                            rs.getString("email"),
                            rs.getString("phonenumber"),
                            rs.getInt("parent_id"));
                }
            } catch (Exception e) {
                System.out.println("Error querying students: " + e.getMessage());
            }

            // Query transcripts
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, studentid, studentname, coursecode, coursename, grade, term FROM transcripts")) {
                System.out.println("\n--- Transcripts Table ---");
                while (rs.next()) {
                    System.out.printf("ID: %d | StudentID: %d | StudentName: %s | Code: %s | Course: %s | Grade: %s | Term: %s\n",
                            rs.getInt("id"),
                            rs.getString("studentid"),
                            rs.getString("studentname"),
                            rs.getString("coursecode"),
                            rs.getString("coursename"),
                            rs.getString("grade"),
                            rs.getString("term"));
                }
            } catch (Exception e) {
                System.out.println("Error querying transcripts: " + e.getMessage());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
