package main;

import java.util.List;
import java.util.Scanner;

import dao.*;
import model.Student;
import exception.InvalidStudentDataException;

public class StudentManagementApp {

    static Scanner sc = new Scanner(System.in);

    public static void validate(Student student) throws InvalidStudentDataException {

        if (student.getName().isEmpty() || student.getName().matches("\\d+"))
            throw new InvalidStudentDataException("Invalid Name");

        if (!student.getEmail().contains("@"))
            throw new InvalidStudentDataException("Invalid Email");

        if (student.getAge() <= 0)
            throw new InvalidStudentDataException("Age must be positive");

        if (!student.getMobile().matches("\\d{10}"))
            throw new InvalidStudentDataException("Mobile must be 10 digits");
    }

    public static void main(String[] args) {

        StudentDAO dao = new MySQLStudentDAO(); // Runtime Polymorphism

        while (true) {

            System.out.println("\n1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Update Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Exit");

            int choice = sc.nextInt();

            try {

                switch (choice) {

                    case 1:
                        sc.nextLine();
                        System.out.print("Name: ");
                        String name = sc.nextLine();

                        System.out.print("Email: ");
                        String email = sc.nextLine();

                        System.out.print("Age: ");
                        int age = sc.nextInt();

                        System.out.print("Mobile: ");
                        String mobile = sc.next();

                        Student s = new Student(name, email, age, mobile);
                        validate(s);
                        dao.addStudent(s);
                        break;

                    case 2:
                        List<Student> list = dao.getAllStudents();
                        list.forEach(st ->
                                System.out.println(st.getId() + " " +
                                        st.getName() + " " +
                                        st.getEmail() + " " +
                                        st.getAge() + " " +
                                        st.getMobile()));
                        break;

                    case 3:
                        System.out.print("Enter ID to update: ");
                        int id = sc.nextInt();
                        sc.nextLine();

                        System.out.print("New Name: ");
                        String newName = sc.nextLine();

                        System.out.print("New Email: ");
                        String newEmail = sc.nextLine();

                        System.out.print("New Age: ");
                        int newAge = sc.nextInt();

                        System.out.print("New Mobile: ");
                        String newMobile = sc.next();

                        Student updated = new Student(id, newName, newEmail, newAge, newMobile);
                        validate(updated);
                        dao.updateStudent(updated);
                        break;

                    case 4:
                        System.out.print("Enter ID to delete: ");
                        int deleteId = sc.nextInt();
                        dao.deleteStudent(deleteId);
                        break;

                    case 5:
                        System.exit(0);
                }

            } catch (InvalidStudentDataException e) {
                System.out.println("Validation Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Database Error: " + e.getMessage());
            }
        }
    }
}