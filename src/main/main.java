package main;

import Config.config;
import java.util.*;

public class main {

    public static void viewStudents() {
        String sql = "SELECT * FROM tbl_student";
        String[] headers = {"ID", "Name", "Email", "Course", "Year", "Section", "Status"};
        String[] cols = {"s_id", "s_name", "s_email", "s_course", "s_year", "s_section", "s_status"};
        config con = new config();
        con.viewRecords(sql, headers, cols);
    }

    public static void viewAttendances() {
        String sql = "SELECT * FROM tbl_attendance";
        String[] headers = {"ID", "Student", "Date", "Status"};
        String[] cols = {"a_id", "a_student", "a_date", "a_status"};
        config con = new config();
        con.viewRecords(sql, headers, cols);
    }

    public static void viewSubjects() {
        String sql = "SELECT * FROM tbl_subject";
        String[] headers = {"ID", "Code", "Name", "Teacher"};
        String[] cols = {"sub_id", "sub_code", "sub_name", "sub_teacher"};
        config con = new config();
        con.viewRecords(sql, headers, cols);
    }

    public static void main(String[] args) {
        config con = new config();
        con.connectDB();
        Scanner sc = new Scanner(System.in);
        int choice;
        char cont;

        do {
            System.out.println("\n===== STUDENT ATTENDANCE SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter Email: ");
                    String em = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String pas = sc.nextLine();

                    String qry = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = con.fetchRecords(qry, em, pas);

                    if (result.isEmpty()) {
                        System.out.println("INVALID CREDENTIALS!");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String stat = user.get("u_status").toString();
                        String type = user.get("u_type").toString();

                        if (stat.equalsIgnoreCase("Pending")) {
                            System.out.println("Account is Pending. Contact the Admin!");
                        } else {
                            System.out.println("\nLOGIN SUCCESS! Welcome, " + user.get("u_name"));
                            if (type.equalsIgnoreCase("Admin")) {
                                adminDashboard(con, sc);
                            } else {
                                studentattendanceDashboard(con, sc);
                            }
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();

                    // check for duplicate email
                    while (true) {
                        String checkEmail = "SELECT * FROM tbl_users WHERE u_email = ?";
                        List<Map<String, Object>> exists = con.fetchRecords(checkEmail, email);
                        if (exists.isEmpty()) break;
                        System.out.print("Email already exists, enter another: ");
                        email = sc.nextLine();
                    }

                    System.out.print("Enter User Type (1 - Admin / 2 - Teacher): ");
                    int t = sc.nextInt();
                    sc.nextLine();
                    String tp = (t == 1) ? "Admin" : "Teacher";

                    System.out.print("Enter Password: ");
                    String pass = sc.nextLine();

                    String insert = "INSERT INTO tbl_users(u_name, u_email, u_pass, u_type, u_status) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(insert, name, email, pass, tp, "Pending");
                    System.out.println("Registration successful! Wait for Admin approval.");
                    break;

                case 3:
                    System.out.println("Exiting system...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nReturn to login menu? (Y/N): ");
            cont = sc.next().charAt(0);
            sc.nextLine();

        } while (cont == 'Y' || cont == 'y');

        sc.close();
    }

// ==== ADMIN DASHBOARD ====
public static void adminDashboard(config con, Scanner inp) {
    char cont;
    do {
        System.out.println("\n===== ADMIN DASHBOARD =====");
        System.out.println("1. Approve Users");
        System.out.println("2. View Users");
        System.out.println("3. View Student Attendance Records");
        System.out.println("4. Logout");
        System.out.print("Enter choice: ");
        int act = inp.nextInt();
        inp.nextLine();

        switch (act) {
            case 1:
                // === APPROVE USERS ===
                String query = "SELECT * FROM tbl_users";
                String[] h = {"ID", "Name", "Email", "Password", "Type", "Status"};
                String[] c = {"u_id", "u_name", "u_email", "u_pass", "u_type", "u_status"};
                con.viewRecords(query, h, c);

                System.out.print("Enter user ID to approve: ");
                int id = inp.nextInt();
                String sql = "UPDATE tbl_users SET u_status=? WHERE u_id=?";
                con.updateRecord(sql, "Approved", id);
                System.out.println("User approved successfully!");
                break;

            case 2:
                // === VIEW USERS ===
                String vquery = "SELECT * FROM tbl_users";
                String[] vh = {"ID", "Name", "Email", "Password", "Type", "Status"};
                String[] vc = {"u_id", "u_name", "u_email", "u_pass", "u_type", "u_status"};
                con.viewRecords(vquery, vh, vc);
                break;

            case 3:
                // === VIEW STUDENT ATTENDANCE ONLY ===
                System.out.println("\n===== VIEW STUDENT ATTENDANCE RECORDS =====");
                String aquery = "SELECT * FROM tbl_attendance";
                String[] ah = {"ID", "Student", "Date", "Status"};
                String[] ac = {"a_id", "a_student", "a_date", "a_status"};
                con.viewRecords(aquery, ah, ac);
                break;

            case 4:
                System.out.println("Logging out...");
                return;

            default:
                System.out.println("Invalid choice! Please try again.");
        }

        System.out.print("\nReturn to Admin Dashboard? (Y/N): ");
        cont = inp.next().charAt(0);
        inp.nextLine();

    } while (cont == 'Y' || cont == 'y');
}

    // ==== STUDENT ATTENDANCE DASHBOARD ====
    public static void studentattendanceDashboard(config con, Scanner inp) {
        char cont;
        do {
            System.out.println("\n===== STUDENT ATTENDANCE DASHBOARD =====");
            System.out.println("1. Student");
            System.out.println("2. Attendance Records");
            System.out.println("3. Subject");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int action = inp.nextInt();
            inp.nextLine();

            switch (action) {
                case 1:
                    studentMenu(con, inp);
                    break;
                case 2:
                    attendanceMenu(con, inp);
                    break;
                case 3:
                    subjectMenu(con, inp);
                case 4:
                     System.out.println("Logging out...");
                    return;
                default:
                    System.out.println(" Invalid choice!");
            }

            System.out.print("\nReturn to Student Dashboard? (Y/N): ");
            cont = inp.next().charAt(0);
            inp.nextLine();
        } while (cont == 'Y' || cont == 'y');
    }

   // ==== STUDENT MENU ====
    public static void studentMenu(config con, Scanner inp) {
        char sub;
        do {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. Add Students");
            System.out.println("2. View Students");
            System.out.println("3. Update Students");
            System.out.println("4. Delete Students");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");
            int ch = inp.nextInt();
            inp.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Name: ");
                    String name = inp.nextLine();
                    System.out.print("Enter Email: ");
                    String email = inp.nextLine();
                    System.out.print("Enter Course: ");
                    String course = inp.nextLine();
                    System.out.print("Enter Year: ");
                    String year = inp.nextLine();
                    System.out.print("Enter Section: ");
                    String section = inp.nextLine();
                    System.out.print("Enter Status: ");
                    String status = inp.nextLine();

                    String sql = "INSERT INTO tbl_student(s_name, s_email, s_course, s_year, s_section, s_status) VALUES (?, ?, ?, ?, ?, ?)";
                    con.addRecord(sql, name, email, course, year, section, status);
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    viewStudents();
                    System.out.print("Enter Student ID to update: ");
                    int id = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Status: ");
                    String s_status = inp.nextLine();
                    sql = "UPDATE tbl_student SET s_status=? WHERE s_id=?";
                    con.updateRecord(sql, s_status, id);
                    break;

                case 4:
                    viewStudents();
                    System.out.print("Enter Student ID to delete: ");
                    int del = inp.nextInt();
                    sql = "DELETE FROM tbl_student WHERE s_id=?";
                    con.deleteRecord(sql, del);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nContinue in Student Menu? (Y/N): ");
            sub = inp.next().charAt(0);
            inp.nextLine();
        } while (sub == 'Y' || sub == 'y');
    }

    // ==== SUBJECT MENU ====
    public static void subjectMenu(config con, Scanner inp) {
        char sub;
        do {
            System.out.println("\n===== SUBJECT MENU =====");
            System.out.println("1. Add Subjects");
            System.out.println("2. View Subjects");
            System.out.println("3. Update Subjects");
            System.out.println("4. Delete Subjects");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");
            int ch = inp.nextInt();
            inp.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Subject Code: ");
                    String code = inp.nextLine();
                    System.out.print("Enter Subject Name: ");
                    String name = inp.nextLine();
                    System.out.print("Enter Subject Teacher: ");
                    String teacher = inp.nextLine();

                    String sql = "INSERT INTO tbl_subject(sub_code, sub_name, sub_teacher) VALUES (?, ?, ?)";
                    con.addRecord(sql, code, name, teacher);
                    break;

                case 2:
                    viewSubjects();
                    break;

                case 3:
                    viewSubjects();
                    System.out.print("Enter Subject ID to update: ");
                    int id = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Teacher: ");
                    String newTeacher = inp.nextLine();
                    sql = "UPDATE tbl_subject SET sub_teacher=? WHERE sub_id=?";
                    con.updateRecord(sql, newTeacher, id);
                    break;

                case 4:
                    viewSubjects();
                    System.out.print("Enter Subject ID to delete: ");
                    int del = inp.nextInt();
                    sql = "DELETE FROM tbl_subject WHERE sub_id=?";
                    con.deleteRecord(sql, del);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nContinue in Subject Menu? (Y/N): ");
            sub = inp.next().charAt(0);
            inp.nextLine();
        } while (sub == 'Y' || sub == 'y');
    }

   // ==== ATTENDANCE MENU ====
    public static void attendanceMenu(config con, Scanner inp) {
        char sub;
        do {
            System.out.println("\n===== ATTENDANCE MENU =====");
            System.out.println("1. Add Attendance");
            System.out.println("2. View Attendance");
            System.out.println("3. Update Attendance");
            System.out.println("4. Delete Attendance");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");
            int ch = inp.nextInt();
            inp.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Student Name: ");
                    String student = inp.nextLine();
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    String date = inp.nextLine();
                    System.out.print("Enter Status (PRESENT / ABSENT): ");
                    String status = inp.nextLine();

                    String sql = "INSERT INTO tbl_attendance(a_student, a_date, a_status) VALUES (?, ?, ?)";
                    con.addRecord(sql, student, date, status);
                    break;

                case 2:
                    viewAttendances();
                    break;

                case 3:
                    viewAttendances();
                    System.out.print("Enter Attendance ID to update: ");
                    int id = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Student: ");
                    String newStudent = inp.nextLine();
                    System.out.print("Enter New Date: ");
                    String newdate = inp.nextLine();
                    System.out.print("Enter New Status (PRESENT / ABSENT): ");
                    String newstatus = inp.nextLine();
                    sql = "UPDATE tbl_attendance SET a_newstatus=? WHERE a_id=?";
                    con.updateRecord(sql, newstatus, id);
                    break;

                case 4:
                      viewSubjects();
                    System.out.print("Enter Attendance ID to delete: ");
                    int del = inp.nextInt();
                    sql = "DELETE FROM tbl_attendance WHERE a_id=?";
                    con.deleteRecord(sql, del);
                    break;
                    
                case 5:
                    return;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nContinue in Attendance Menu? (Y/N): ");
            sub = inp.next().charAt(0);
            inp.nextLine();
        } while (sub == 'Y' || sub == 'y');
    }

}
