package Lab3;

import Lab1.Course;
import Lab1.GraduateStudent;
import Lab1.Student;
import Lab1.UndergraduateStudent;
import Lab2.CourseDAO;
import Lab2.CourseDAOImpl;
import Lab2.EnrollmentDAO;
import Lab2.EnrollmentDAOImpl;
import Lab2.StudentDAO;
import Lab2.StudentDAOImpl;

import java.sql.SQLException;
import java.util.List;

public class UniversityApp {

    private final StudentDAO studentDAO = new StudentDAOImpl();
    private final CourseDAO courseDAO = new CourseDAOImpl();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAOImpl();
    private final EnrollmentReportDAO reportDAO = new EnrollmentReportDAO();
    private final ConsoleInput input = new ConsoleInput();

    @FunctionalInterface
    private interface DbAction {
        void run() throws SQLException;
    }

    public static void main(String[] args) {
        new UniversityApp().start();
    }

    private void start() {
        System.out.println("=== University Management System ===");

        if (!setUpDatabase()) {
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Choose an option: ", 0, 11);
            System.out.println();

            switch (choice) {
                case 1 -> safely(this::addStudent);
                case 2 -> safely(this::removeStudent);
                case 3 -> safely(this::listStudents);
                case 4 -> safely(this::addCourse);
                case 5 -> safely(this::removeCourse);
                case 6 -> safely(this::listCourses);
                case 7 -> safely(this::enrollStudent);
                case 8 -> safely(this::updateMark);
                case 9 -> safely(this::unenrollStudent);
                case 10 -> safely(this::viewAllStudentsWithCourses);
                case 11 -> safely(this::viewOneStudentWithCourses);
                case 0 -> running = false;
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""
                ------------------------------------
                 STUDENTS
                  1. Add student
                  2. Remove student
                  3. List students
                 COURSES
                  4. Add course
                  5. Remove course
                  6. List courses
                 ENROLLMENTS
                  7. Enroll student in course
                  8. Update a student's mark
                  9. Remove student from course
                 REPORTS (JOIN queries)
                 10. View all students with their courses
                 11. View one student with their courses
                  0. Exit
                ------------------------------------""");
    }


    private boolean setUpDatabase() {
        try {
            studentDAO.createTable();
            courseDAO.createTable();
            enrollmentDAO.createTable();
            System.out.println("Connected to database. Tables are ready.\n");
            return true;
        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check that PostgreSQL is running, the database exists, "
                    + "and the details in Lab2.DatabaseConnection are correct.");
            return false;
        }
    }


    private void addStudent() throws SQLException {
        String name = input.readText("Name: ", 50);
        String email = input.readEmail("Email: ");
        String gender = input.readOption("Gender", List.of("female", "male"));
        int age = input.readInt("Age (16-100): ", 16, 100);
        String department = input.readText("Department: ", 100);
        int year = input.readInt("Year of study (1-7): ", 1, 7);
        String type = input.readOption("Student type", List.of("Undergraduate", "Graduate"));

        Student student = type.equals("Graduate")
                ? new GraduateStudent(0, name, email, age, gender, department, year)
                : new UndergraduateStudent(0, name, email, age, gender, department, year);

        int newId = studentDAO.create(student);
        System.out.println("Student added with ID " + newId + ".");
    }

    private void removeStudent() throws SQLException {
        int id = input.readInt("Student ID to remove: ", 1, Integer.MAX_VALUE);
        Student student = studentDAO.findById(id);
        if (student == null) {
            System.out.println("No student with ID " + id + ".");
            return;
        }
        if (!input.confirm("Remove " + student.getStudentName() + " and all their enrollments?")) {
            System.out.println("Cancelled.");
            return;
        }
        studentDAO.deleteById(id);
        System.out.println("Student removed.");
    }

    private void listStudents() throws SQLException {
        List<Student> students = studentDAO.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        System.out.printf("%-5s %-22s %-28s %-8s %-4s %-20s %-5s %-13s%n",
                "ID", "Name", "Email", "Gender", "Age", "Department", "Year", "Type");
        for (Student s : students) {
            System.out.printf("%-5d %-22s %-28s %-8s %-4d %-20s %-5d %-13s%n",
                    s.getStudentId(), s.getStudentName(), s.getEmailAddress(), s.getGender(),
                    s.getAge(), s.getDepartment(), s.getYearOfStudy(), s.getStudentType());
        }
    }


    private void addCourse() throws SQLException {
        String name = input.readText("Course name: ", 50);
        int credits = input.readInt("Credit hours (1-30): ", 1, 30);
        String department = input.readText("Department: ", 100);

        int newId = courseDAO.create(new Course(0, name, credits, department));
        System.out.println("Course added with ID " + newId + ".");
    }

    private void removeCourse() throws SQLException {
        int id = input.readInt("Course ID to remove: ", 1, Integer.MAX_VALUE);
        Course course = courseDAO.findById(id);
        if (course == null) {
            System.out.println("No course with ID " + id + ".");
            return;
        }
        List<String> enrolled = reportDAO.findStudentNamesInCourse(id);
        String warning = enrolled.isEmpty() ? "" : " (" + enrolled.size() + " student(s) will be unenrolled)";
        if (!input.confirm("Remove " + course.getCourseName() + warning + "?")) {
            System.out.println("Cancelled.");
            return;
        }
        courseDAO.deleteById(id);
        System.out.println("Course removed.");
    }

    private void listCourses() throws SQLException {
        List<Course> courses = courseDAO.findAll();
        if (courses.isEmpty()) {
            System.out.println("No courses yet.");
            return;
        }
        System.out.printf("%-5s %-30s %-8s %-25s%n", "ID", "Course", "Credits", "Department");
        for (Course c : courses) {
            System.out.printf("%-5s %-30s %-8d %-25s%n",
                    c.getCourseId(), c.getCourseName(), c.getCreditHours(), c.getDepartment());
        }
    }


    private void enrollStudent() throws SQLException {
        int studentId = input.readInt("Student ID: ", 1, Integer.MAX_VALUE);
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            System.out.println("No student with ID " + studentId + ".");
            return;
        }
        int courseId = input.readInt("Course ID: ", 1, Integer.MAX_VALUE);
        Course course = courseDAO.findById(courseId);
        if (course == null) {
            System.out.println("No course with ID " + courseId + ".");
            return;
        }
        enrollmentDAO.enroll(studentId, courseId);
        System.out.println(student.getStudentName() + " enrolled in " + course.getCourseName() + ".");
    }

    private void updateMark() throws SQLException {
        int studentId = input.readInt("Student ID: ", 1, Integer.MAX_VALUE);
        int courseId = input.readInt("Course ID: ", 1, Integer.MAX_VALUE);
        double mark = input.readDouble("Mark (0-100): ", 0, 100);

        if (enrollmentDAO.updateMark(studentId, courseId, mark)) {
            System.out.println("Mark updated.");
        } else {
            System.out.println("That student is not enrolled in that course.");
        }
    }

    private void unenrollStudent() throws SQLException {
        int studentId = input.readInt("Student ID: ", 1, Integer.MAX_VALUE);
        int courseId = input.readInt("Course ID: ", 1, Integer.MAX_VALUE);

        if (enrollmentDAO.delete(studentId, courseId)) {
            System.out.println("Student removed from the course.");
        } else {
            System.out.println("That student is not enrolled in that course.");
        }
    }

    private void viewAllStudentsWithCourses() throws SQLException {
        List<EnrollmentReportDAO.StudentWithCourses> students = reportDAO.findAllStudentsWithCourses();
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        for (EnrollmentReportDAO.StudentWithCourses s : students) {
            printStudentWithCourses(s);
        }
    }

    private void viewOneStudentWithCourses() throws SQLException {
        int id = input.readInt("Student ID: ", 1, Integer.MAX_VALUE);
        EnrollmentReportDAO.StudentWithCourses s = reportDAO.findStudentWithCourses(id);
        if (s == null) {
            System.out.println("No student with ID " + id + ".");
            return;
        }
        printStudentWithCourses(s);
    }

    private void printStudentWithCourses(EnrollmentReportDAO.StudentWithCourses s) {
        System.out.printf("[%d] %s <%s> - %s%n", s.studentId(), s.StudentName(), s.email(), s.studentType());
        if (s.courses().isEmpty()) {
            System.out.println("     (not enrolled in any course)");
            return;
        }
        int totalCredits = 0;
        for (EnrollmentReportDAO.EnrolledCourse c : s.courses()) {
            String mark = c.mark() == null ? "no mark yet" : "mark " + c.mark();
            System.out.printf("     - [%d] %s (%d credits) - %s%n",
                    c.courseId(), c.courseName(), c.creditHours(), mark);
            totalCredits += c.creditHours();
        }
        System.out.println("     Total credits: " + totalCredits);
    }

    private void safely(DbAction action) {
        try {
            action.run();
        } catch (SQLException e) {
            System.out.println("  ! " + describe(e));
        } catch (IllegalArgumentException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }

    private String describe(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        return switch (state) {
            case "23505" -> "Duplicate value: that email is already used, or the student is already enrolled in this course.";
            case "23503" -> "That student or course does not exist.";
            case "23514" -> "A value is not allowed: " + e.getMessage();
            case "23502" -> "A required field is missing.";
            case "22001" -> "A value is too long for the database.";
            default -> state.startsWith("08")
                    ? "Lost connection to the database. Is PostgreSQL running?"
                    : "Database error: " + e.getMessage();
        };
    }
}