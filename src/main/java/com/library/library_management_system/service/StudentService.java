package com.library.library_management_system.service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import com.library.library_management_system.model.BookTransaction;
//  Import Student and StudentRepository module here
import com.library.library_management_system.model.Student;
import com.library.library_management_system.repository.BookTransactionRepository;
import com.library.library_management_system.repository.StudentRepository;

// Stereotype package to use Service
import org.springframework.stereotype.Service;

// In spring it tells that this class contains Business or Service Logics to manage object
@Service
public class StudentService {

    // Repository Injection or dependency Injection
    // service needs the repository to communicate with the database.

    private final StudentRepository studentRepository;
    private final BookTransactionRepository bookTransactionRepository;
    // Spring automatically gives StudentRepository object to Constructor
    public StudentService(StudentRepository studentRepository, BookTransactionRepository bookTransactionRepository){
        this.studentRepository = studentRepository;
        this.bookTransactionRepository = bookTransactionRepository;
    }

    // Generate Random Enrollment
    private Long generateEnrollmentNo() {
        for (int attempt = 0; attempt < 1000; attempt++) {
            long enrollmentNo =
                    ThreadLocalRandom.current().nextLong(10000000L, 100000000L);

            if (!studentRepository.existsByEnrollmentNo(enrollmentNo)) {
                return enrollmentNo;
            }
        }
        throw new IllegalStateException(
                "Unable to generate a unique enrollment number.");
    }

    public Student createStudent(Student student) {
        student.setId(null);
        student.setEnrollmentNo(generateEnrollmentNo());
        return studentRepository.save(student);
    }

    public List<Student> getAllStudents(){
        return studentRepository.findByActiveTrue();
    }

    public List<Student> getInactiveStudents() {
        return studentRepository.findByActiveFalse();
    }

    public String reactivateStudent(Long enrollmentNo){
        Student student = studentRepository.findByEnrollmentNo(enrollmentNo).orElse(null);
        if(student == null){
            return  "NOT_FOUND";
        }
        if(student.isActive()){
            return "ALREADY_ACTIVE";
        }

        student.setActive(true);
        studentRepository.save(student);

        return "REACTIVATED";
    }


    public Student getStudentById(Long enrollmentNo){
        return studentRepository.findByEnrollmentNo(enrollmentNo).orElse(null);
    }

    public Student updateStudent(Long enrollmentNo, Student updatedStudent){
        // Find the Student is it in database
        Student existingStudent = studentRepository.findByEnrollmentNo(enrollmentNo).orElse(null);

        if (existingStudent == null){
            return null;
        }
        // Field Which required to be updated
        existingStudent.setName(updatedStudent.getName());
        existingStudent.setPhone(updatedStudent.getPhone());

        // Make database updated with new one
        return studentRepository.save(existingStudent);
    }

    public String deleteStudent(Long enrollmentNo) {

        // Find student using enrollment number
        Student student = studentRepository.findByEnrollmentNo(enrollmentNo).orElse(null);

        if (student == null) {
            return "NOT_FOUND";
        }

        // Validate outstanding fine
        if (student.getFineBalance() != null
                && student.getFineBalance().compareTo(BigDecimal.ZERO) > 0) {
            return "FINE_PENDING";
        }

        // Never physically delete the student
        student.setActive(false);
        studentRepository.save(student);

        return "INACTIVE";
    }

// It counts all student records in your database.
    public long getTotalStudents() {
        return studentRepository.count();
    }
}