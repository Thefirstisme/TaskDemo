package com.ai.bookcatalog.repository.impl;

import com.ai.bookcatalog.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryBookRepositoryTest {
    
    private InMemoryBookRepository repository;
    
    @BeforeEach
    void setUp() {
        repository = new InMemoryBookRepository();
    }
    
    @Test
    void testSave_NewBook_ShouldAssignId() {
        Book book = Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .price(99.9)
                .build();
        
        Book savedBook = repository.save(book);
        
        assertNotNull(savedBook.getId());
        assertEquals("Java编程思想", savedBook.getTitle());
    }
    
    @Test
    void testSave_ExistingBook_ShouldUpdate() {
        Book book = Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        Book savedBook = repository.save(book);
        savedBook.setPrice(89.9);
        
        Book updatedBook = repository.save(savedBook);
        
        assertEquals(89.9, updatedBook.getPrice());
    }
    
    @Test
    void testFindById_ExistingBook_ShouldReturnBook() {
        Book book = Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        Book savedBook = repository.save(book);
        
        Optional<Book> foundBook = repository.findById(savedBook.getId());
        
        assertTrue(foundBook.isPresent());
        assertEquals("Java编程思想", foundBook.get().getTitle());
    }
    
    @Test
    void testFindById_NonExistentBook_ShouldReturnEmpty() {
        Optional<Book> foundBook = repository.findById(999L);
        
        assertFalse(foundBook.isPresent());
    }
    
    @Test
    void testFindAll_ShouldReturnAllBooks() {
        repository.save(Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build());
        
        repository.save(Book.builder()
                .title("深入理解Java虚拟机")
                .author("周志明")
                .isbn("978-7-111-23456-7")
                .build());
        
        List<Book> books = repository.findAll();
        
        assertEquals(2, books.size());
    }
    
    @Test
    void testDeleteById_ExistingBook_ShouldDelete() {
        Book book = Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        Book savedBook = repository.save(book);
        
        repository.deleteById(savedBook.getId());
        
        Optional<Book> foundBook = repository.findById(savedBook.getId());
        
        assertFalse(foundBook.isPresent());
    }
    
    @Test
    void testExistsById_ExistingBook_ShouldReturnTrue() {
        Book book = Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        Book savedBook = repository.save(book);
        
        assertTrue(repository.existsById(savedBook.getId()));
    }
    
    @Test
    void testExistsById_NonExistentBook_ShouldReturnFalse() {
        assertFalse(repository.existsById(999L));
    }
    
    @Test
    void testFindByAuthor_ShouldReturnMatchingBooks() {
        repository.save(Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build());
        
        repository.save(Book.builder()
                .title("Effective Java")
                .author("Joshua Bloch")
                .isbn("978-7-111-23456-7")
                .build());
        
        List<Book> books = repository.findByAuthor("Bruce Eckel");
        
        assertEquals(1, books.size());
        assertEquals("Java编程思想", books.get(0).getTitle());
    }
    
    @Test
    void testFindByCategory_ShouldReturnMatchingBooks() {
        repository.save(Book.builder()
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .category("编程")
                .build());
        
        repository.save(Book.builder()
                .title("红楼梦")
                .author("曹雪芹")
                .isbn("978-7-111-23456-7")
                .category("文学")
                .build());
        
        List<Book> books = repository.findByCategory("编程");
        
        assertEquals(1, books.size());
        assertEquals("Java编程思想", books.get(0).getTitle());
    }
}
