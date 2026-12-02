package com.library.library_management_system.controller;

import com.library.library_management_system.model.BookTransaction;
import com.library.library_management_system.service.BookTransactionService;

import java.util.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController

public class BookTransactionController {
    private final BookTransactionService bookTransactionService;

    public BookTransactionController(BookTransactionService bookTransactionService){
        this.bookTransactionService = bookTransactionService;
    }

    @PostMapping("/book_transactions")
    public BookTransaction createBookTransaction(@RequestBody BookTransaction bookTransaction){
        // getAuthentication() retrieves the currently logged-in user's authentication. & getName() retrieves their identity.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // getAuthorities() retrieves the logged-in user's role.
        // stream() examines the authorities.
        // map() extracts the role names.
        // filter() selects only the two roles we expect.
        // findFirst() finds the matching role.
        // orElseThrow() prevents proceeding if no recognized role exists.
        String role = authentication.getAuthorities().stream().map(authority -> authority.getAuthority())
                                                .filter(authority -> authority.equals("ROLE_ADMIN")
                                                    || authority.equals("ROLE_LIBRARIAN")).findFirst()
                                                .orElseThrow(() -> new IllegalStateException("User role not found"));
                                                
        String librarianId = null;
        if("ROLE_LIBRARIAN".equals(role)){
            librarianId = authentication.getName();
        }

        return bookTransactionService.createBookTransaction(bookTransaction, librarianId);
    }

    @GetMapping("/book_transactions")
    public List<BookTransaction> getAllBookTransactions(){
        return bookTransactionService.getAllBookTransaction();
    }

    @GetMapping("/book_transactions/{bookCode}")
    public List<BookTransaction> getAllBookTransactionsByCode(@PathVariable String bookCode) {
        return bookTransactionService.getBookTransactionByCode(bookCode);
    }

    @GetMapping("/book_transactions/student/{enrollmentNo:\\d+}")
    public List<BookTransaction> getBookTransactionByStudent(@PathVariable Long enrollmentNo) {
        return bookTransactionService.getBookTransactionsByStudent(enrollmentNo);
    }
    

    @PutMapping("/book_transactions/return/{transactionId}")
    public BookTransaction returnBook(@PathVariable Long transactionId) {
        return bookTransactionService.returnBook(transactionId);
    }
}
