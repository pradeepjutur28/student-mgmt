package com.example.studentmgmt.config;

import com.example.studentmgmt.entity.Course;
import com.example.studentmgmt.entity.Student;
import com.example.studentmgmt.entity.User;
import com.example.studentmgmt.repository.CourseRepository;
import com.example.studentmgmt.repository.StudentRepository;
import com.example.studentmgmt.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create default users with password "password123"
        String encodedPassword = passwordEncoder.encode("password123");

        if (!userRepository.existsByUsername("admin")) {
            User admin = new User("admin", encodedPassword, "ADMIN");
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("user")) {
            User user = new User("user", encodedPassword, "USER");
            userRepository.save(user);
        }

        if (!userRepository.existsByUsername("teacher")) {
            User teacher = new User("teacher", encodedPassword, "TEACHER");
            userRepository.save(teacher);
        }

        // Create sample courses
        Course course1 = null;
        Course course2 = null;
        Course course3 = null;

        if (!courseRepository.existsByCode("CS101")) {
            course1 = new Course("Introduction to Computer Science", "CS101", 
                    "Basic concepts of programming and computer science", 3);
            course1 = courseRepository.save(course1);
        } else {
            course1 = courseRepository.findByCode("CS101").orElse(null);
        }

        if (!courseRepository.existsByCode("MATH201")) {
            course2 = new Course("Calculus II", "MATH201", 
                    "Advanced calculus including integration techniques", 4);
            course2 = courseRepository.save(course2);
        } else {
            course2 = courseRepository.findByCode("MATH201").orElse(null);
        }

        if (!courseRepository.existsByCode("ENG102")) {
            course3 = new Course("English Composition", "ENG102", 
                    "Academic writing and critical thinking", 3);
            course3 = courseRepository.save(course3);
        } else {
            course3 = courseRepository.findByCode("ENG102").orElse(null);
        }

        // Create sample students
        if (!studentRepository.existsByEmail("john.doe@email.com")) {
            Student student1 = new Student("John", "Doe", "john.doe@email.com");
            student1 = studentRepository.save(student1);
            if (course1 != null) student1.enrollInCourse(course1);
            if (course2 != null) student1.enrollInCourse(course2);
            studentRepository.save(student1);
        }

        if (!studentRepository.existsByEmail("jane.smith@email.com")) {
            Student student2 = new Student("Jane", "Smith", "jane.smith@email.com");
            student2 = studentRepository.save(student2);
            if (course1 != null) student2.enrollInCourse(course1);
            if (course3 != null) student2.enrollInCourse(course3);
            studentRepository.save(student2);
        }

        if (!studentRepository.existsByEmail("bob.wilson@email.com")) {
            Student student3 = new Student("Bob", "Wilson", "bob.wilson@email.com");
            student3 = studentRepository.save(student3);
            if (course2 != null) student3.enrollInCourse(course2);
            studentRepository.save(student3);
        }

        System.out.println("=".repeat(50));
        System.out.println("Data initialization completed!");
        System.out.println("=".repeat(50));
        System.out.println("Available users (all passwords are 'password123'):");
        System.out.println("  - admin (ADMIN role)");
        System.out.println("  - user (USER role)");
        System.out.println("  - teacher (TEACHER role)");
        System.out.println("=".repeat(50));
    }
}
