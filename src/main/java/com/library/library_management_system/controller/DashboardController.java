package com.library.library_management_system.controller;

import com.library.library_management_system.model.BookTransaction;
import com.library.library_management_system.model.FinePayment;
import com.library.library_management_system.repository.BookTransactionRepository;
import com.library.library_management_system.repository.FinePaymentRepository;
import org.springframework.web.bind.annotation.RestController;

import com.library.library_management_system.service.BookService;
import com.library.library_management_system.service.BookTransactionService;
import com.library.library_management_system.service.StudentService;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
public class DashboardController {
    
    private final FinePaymentRepository finePaymentRepository;
    private final BookTransactionRepository bookTransactionRepository;
    private final StudentService studentService;
    private final BookService bookService;

    public DashboardController(StudentService studentService, BookService bookService, BookTransactionRepository bookTransactionRepository, FinePaymentRepository finePaymentRepository){
        this.studentService = studentService;
        this.bookService = bookService;
        this.bookTransactionRepository = bookTransactionRepository;
        this.finePaymentRepository = finePaymentRepository;
    }

// Return the count as a number to dashboard.
    @GetMapping("/dashboard/total-students")
    public long getTotalStudents() {
        return studentService.getTotalStudents();
    }
    
    @GetMapping("/dashboard/total-books")
    public long getTotalBooks() {
        return bookService.getTotalBooks();
    }
// Count only Issued book
    @GetMapping("/dashboard/issued-books")
    public long getTotalIssuedBooks() {
        return bookTransactionRepository.countByStatus(BookTransaction.TransactionStatus.ISSUED);
    }

    @GetMapping("/dashboard/total-fine-payments")
    public BigDecimal getTotalFinePayment() {
        
        BigDecimal total = finePaymentRepository.sumAmountByStatus(FinePayment.PaymentStatus.PAID);

        return total != null ? total : BigDecimal.ZERO;
    }

}
