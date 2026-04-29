package com.ai.bookcatalog.controller;

import com.ai.bookcatalog.dto.BookRequestDTO;
import com.ai.bookcatalog.dto.BookResponseDTO;
import com.ai.bookcatalog.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {
    
    private final BookService bookService;
    
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    
    @PostMapping
    public ResponseEntity<?> createBook(@Valid @RequestBody BookRequestDTO requestDTO) {
        try {
            BookResponseDTO createdBook = bookService.createBook(requestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
        } catch (Exception e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        try {
            BookResponseDTO book = bookService.getBookById(id);
            return ResponseEntity.ok(book);
        } catch (RuntimeException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
    
    @GetMapping
    public ResponseEntity<List<BookResponseDTO>> getAllBooks() {
        List<BookResponseDTO> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Long id, 
                                       @Valid @RequestBody BookRequestDTO requestDTO) {
        try {
            BookResponseDTO updatedBook = bookService.updateBook(id, requestDTO);
            return ResponseEntity.ok(updatedBook);
        } catch (RuntimeException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        try {
            bookService.deleteBook(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
    
    @GetMapping("/search/author/{author}")
    public ResponseEntity<List<BookResponseDTO>> searchByAuthor(@PathVariable String author) {
        List<BookResponseDTO> books = bookService.searchByAuthor(author);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/search/category/{category}")
    public ResponseEntity<List<BookResponseDTO>> searchByCategory(@PathVariable String category) {
        List<BookResponseDTO> books = bookService.searchByCategory(category);
        return ResponseEntity.ok(books);
    }
    
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, Object> error = new HashMap<>();
        error.put("message", message);
        error.put("status", status.value());
        return ResponseEntity.status(status).body(error);
    }
}
