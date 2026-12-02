package com.library.library_management_system.controller;
import com.library.library_management_system.model.Book;
import com.library.library_management_system.service.BookService;

import java.util.*;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
public class BookController{

    private final BookService bookService;

    public BookController(BookService bookService){
        this.bookService = bookService;
    }

// To Save Data
    @PostMapping ("/books")
    public Book createBook(@RequestBody Book book){
        return bookService.createBook(book);
    }

// To access book
    @GetMapping ("/books")
    public List<Book> getAllBooks(){
        return bookService.getAllBooks();
    }

// To Access Book with Specific Id
    @GetMapping("/books/{bookCode}")
    public Book getBookById(@PathVariable String bookCode){
        return bookService.getBookById(bookCode);
    }

// Adjust Book Quantity
    @PutMapping("/books/{bookCode}/quantity")

// Returns Http Response where body contains different types of data and extracts the Book code from URL and stored in JSON form to sent data
    public ResponseEntity<?> adjustBookQuantity(@PathVariable String bookCode, @RequestBody Map<String, Integer> request) {
        Integer quantityChange = request.get("quantityChange");

        // Validate Quantity
        if(quantityChange == null || quantityChange == 0){
            return ResponseEntity.badRequest().body("Quantity Change must not be Zero");
        }
        try {
            Book updatedBook = bookService.adjustBookQuantity(bookCode, quantityChange);
            if(updatedBook == null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updatedBook);
        } catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


// Delete data
    @DeleteMapping ("/books/{bookCode}")
    public String deleteBook(@PathVariable String bookCode){
        boolean deleted = bookService.deleteBook(bookCode);
        if(!deleted){
            return "Book Not Found";
        }
        return "Book Deleted Successfully";
    }
}