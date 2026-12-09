package Lab3;

import Lab2.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EnrollmentReportDAO {

    public record EnrolledCourse(int courseId, String courseName, int creditHours, Double mark){ }

    public record StudentWithCourses(int studentId,String StudentName, String email,String studentType, List<EnrolledCourse> courses){ }

    private static final String BASE_QUERY = """
            Select s.student_id, s.student_name,s.email,s.student_type,
            c.course_id,c.course_name,c.credit_hours, e.mark
            from students s
            left join enrollments e on e.student_id = s.student_id
            left join courses c on c.course_id = e.course_id
            
            """;

    public List<StudentWithCourses> findAllStudentsWithCourses() throws SQLException {
        String sql = BASE_QUERY + " ORDER BY s.student_id, c.course_name";
        try(Connection conn= DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()){
            return groupByStudent(rs);
        }
    }

    public StudentWithCourses findStudentWithCourses(int studentId) throws SQLException{
        String sql = BASE_QUERY + " WHERE s.student_id = ? ORDER BY c. course_name";



        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet rs = statement.executeQuery()) {
                List<StudentWithCourses> result = groupByStudent(rs);
                return result.isEmpty() ? null : result.get(0);
            }
        }
    }

    public List<String> findStudentNamesInCourse(int courseId) throws SQLException {
        String sql = """
                SELECT s.student_name
                FROM enrollments e
                JOIN students s ON s.student_id = e.student_id
                WHERE e.course_id = ?
                ORDER BY s.student_name
                """;
        List<String> names = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    names.add(rs.getString("student_name"));
                }
            }
        }
        return names;
    }

    private List<StudentWithCourses> groupByStudent(ResultSet rs) throws SQLException {
        Map<Integer, StudentWithCourses> byStudent = new LinkedHashMap<>();

        while (rs.next()) {
            int studentId = rs.getInt("student_id");
            StudentWithCourses student = byStudent.get(studentId);
            if (student == null) {
                student = new StudentWithCourses(studentId,
                        rs.getString("student_name"),
                        rs.getString("email"),
                        rs.getString("student_type"),
                        new ArrayList<>());
                byStudent.put(studentId, student);
            }

            int courseId = rs.getInt("course_id");
            if (!rs.wasNull()) {
                double mark = rs.getDouble("mark");
                Double markOrNull = rs.wasNull() ? null : mark;
                student.courses().add(new EnrolledCourse(courseId,
                        rs.getString("course_name"),
                        rs.getInt("credit_hours"),
                        markOrNull));
            }
        }
        return new ArrayList<>(byStudent.values());
    }
}
