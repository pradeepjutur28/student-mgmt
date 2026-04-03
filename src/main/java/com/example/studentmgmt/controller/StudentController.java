package com.example.studentmgmt.controller;

import com.example.studentmgmt.dto.ApiResponse;
import com.example.studentmgmt.dto.CourseDTO;
import com.example.studentmgmt.dto.EnrollmentRequest;
import com.example.studentmgmt.dto.StudentDTO;
import com.example.studentmgmt.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PostMapping
    public ResponseEntity<StudentDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        StudentDTO createdStudent = studentService.createStudent(studentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(@PathVariable Long id, 
                                                     @Valid @RequestBody StudentDTO studentDTO) {
        return ResponseEntity.ok(studentService.updateStudent(id, studentDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully"));
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<Set<CourseDTO>> getStudentCourses(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentCourses(id));
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<StudentDTO> enrollInCourse(@PathVariable Long id, 
                                                      @Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.ok(studentService.enrollStudentInCourse(id, request.getCourseId()));
    }

    @DeleteMapping("/{studentId}/unenroll/{courseId}")
    public ResponseEntity<StudentDTO> unenrollFromCourse(@PathVariable Long studentId, 
                                                          @PathVariable Long courseId) {
        return ResponseEntity.ok(studentService.unenrollStudentFromCourse(studentId, courseId));
    }
}
