package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Student;

public class MySQLStudentDAO implements StudentDAO {

    private static final String DRIVER = "org.postgresql.Driver";
    private static final String URL = "jdbc:postgresql://localhost:5433/studentdb";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "Soham";

    private Connection getConnection() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER);
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    @Override
    public void addStudent(Student student) throws Exception {
        String sql = "INSERT INTO students(name, email, age, mobile) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setInt(3, student.getAge());
            stmt.setString(4, student.getMobile());
            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Inserting student failed, no rows affected.");
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys != null && keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Student> getAllStudents() throws Exception {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, email, age, mobile FROM students";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Student s = new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getString("mobile"));
                students.add(s);
            }
        }
        return students;
    }

    @Override
    public void updateStudent(Student student) throws Exception {
        String sql = "UPDATE students SET name = ?, email = ?, age = ?, mobile = ? WHERE id = ?";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setInt(3, student.getAge());
            stmt.setString(4, student.getMobile());
            stmt.setInt(5, student.getId());
            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Updating student failed, no rows affected.");
            }
        }
    }

    @Override
    public void deleteStudent(int id) throws Exception {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Deleting student failed, no rows affected.");
            }
        }
    }

    @Override
    public Student getStudentByMobile(String mobile) throws Exception {
        String sql = "SELECT id, name, email, age, mobile FROM students WHERE mobile = ?";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mobile);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getInt("age"),
                            rs.getString("mobile"));
                }
            }
        }
        return null;
    }
}