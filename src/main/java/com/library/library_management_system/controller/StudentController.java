package com.library.library_management_system.controller;
import com.library.library_management_system.model.Student;
import java.util.*;
// "import org.springframework.web.bind.annotation.*" also we can use this here but to learn we use this
import com.library.library_management_system.service.StudentService;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;




// In Spring this class Handles HTTP/REST request
@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }

//  To Save the data
    @PostMapping("/students")
    public Student createStudent(@RequestBody Student student){
        return studentService.createStudent(student);
    }

// To Access the data
    @GetMapping("/students")
    public List<Student> getAllStudents(){
        return studentService.getAllStudents();
    }

// To access data or inactive students list
    @GetMapping("/students/inactive")
    public List<Student> getInactiveStudents() {
        return studentService.getInactiveStudents();
    }
    
// To Access Student with specific ID
    @GetMapping("/students/{enrollmentNo:\\d+}")
    public Student getStudentById(@PathVariable Long enrollmentNo){
        return studentService.getStudentById(enrollmentNo);
    }

// To Update the data of specific student
    @PutMapping("/students/{enrollmentNo}")
    public Student updateStudent(@PathVariable Long enrollmentNo, @RequestBody Student student){
        return studentService.updateStudent(enrollmentNo, student);
    }
    
// Delete the data
    @DeleteMapping("/students/{enrollmentNo}")
    public String deleteStudent(@PathVariable Long enrollmentNo) {

        String result = studentService.deleteStudent(enrollmentNo);

        if (result.equals("NOT_FOUND")) {
            return "Student not found";
        }

        if (result.equals("FINE_PENDING")) {
            return "Cannot deactivate or delete student. Outstanding fine must be cleared first.";
        }

        if (result.equals("INACTIVE")) {
            return "Student marked as inactive successfully";
        }

        if (result.equals("DELETED")) {
            return "Student deleted successfully";
        }

        return "Something went wrong";
    }

    @PutMapping("students/{enrollmentNo:\\d+}/reactivate")
    public String reactivateStudent(@PathVariable Long enrollmentNo) {
        
        String result = studentService.reactivateStudent(enrollmentNo);

        if(result.equals("NOT_FOUND")){
            return "Student not Found";
        }

        if(result.equals("ALREADY_ACTIVE{")){
            return "Student is Already Active";
        }

        if(result.equals("REACTIVATED")){
            return "Student reactivated Successfully";
        }
        
        return "Something went Wrong";
    }
}
    


