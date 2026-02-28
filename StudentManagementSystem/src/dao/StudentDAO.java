package dao;

import java.util.List;
import model.Student;

public interface StudentDAO {

    void addStudent(Student student) throws Exception;

    List<Student> getAllStudents() throws Exception;

    void updateStudent(Student student) throws Exception;

    void deleteStudent(int id) throws Exception;

    Student getStudentByMobile(String mobile) throws Exception;
}