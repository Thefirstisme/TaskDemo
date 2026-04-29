package com.ai.bookcatalog.service.impl;

import com.ai.bookcatalog.dto.BookRequestDTO;
import com.ai.bookcatalog.dto.BookResponseDTO;
import com.ai.bookcatalog.model.Book;
import com.ai.bookcatalog.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookServiceImplTest {
    
    @Mock
    private BookRepository bookRepository;
    
    @InjectMocks
    private BookServiceImpl bookService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateBook_ShouldReturnCreatedBook() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        
        Book savedBook = Book.builder()
                .id(1L)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .price(99.9)
                .build();
        
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);
        
        BookResponseDTO responseDTO = bookService.createBook(requestDTO);
        
        assertNotNull(responseDTO);
        assertEquals(1L, responseDTO.getId());
        assertEquals("Java编程思想", responseDTO.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
    }
    
    @Test
    void testGetBookById_ExistingBook_ShouldReturnBook() {
        Long bookId = 1L;
        Book book = Book.builder()
                .id(bookId)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        
        BookResponseDTO responseDTO = bookService.getBookById(bookId);
        
        assertNotNull(responseDTO);
        assertEquals(bookId, responseDTO.getId());
        assertEquals("Java编程思想", responseDTO.getTitle());
    }
    
    @Test
    void testGetBookById_NonExistentBook_ShouldThrowException() {
        Long bookId = 999L;
        
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> {
            bookService.getBookById(bookId);
        });
    }
    
    @Test
    void testGetAllBooks_ShouldReturnAllBooks() {
        Book book1 = Book.builder()
                .id(1L)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        Book book2 = Book.builder()
                .id(2L)
                .title("深入理解Java虚拟机")
                .author("周志明")
                .isbn("978-7-111-23456-7")
                .build();
        
        when(bookRepository.findAll()).thenReturn(Arrays.asList(book1, book2));
        
        List<BookResponseDTO> books = bookService.getAllBooks();
        
        assertEquals(2, books.size());
    }
    
    @Test
    void testUpdateBook_ExistingBook_ShouldReturnUpdatedBook() {
        Long bookId = 1L;
        Book existingBook = Book.builder()
                .id(bookId)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .price(99.9)
                .build();
        
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想（第4版）");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(109.9);
        
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(any(Book.class))).thenReturn(existingBook);
        
        BookResponseDTO responseDTO = bookService.updateBook(bookId, requestDTO);
        
        assertNotNull(responseDTO);
        verify(bookRepository, times(1)).save(existingBook);
    }
    
    @Test
    void testUpdateBook_NonExistentBook_ShouldThrowException() {
        Long bookId = 999L;
        BookRequestDTO requestDTO = new BookRequestDTO();
        
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> {
            bookService.updateBook(bookId, requestDTO);
        });
    }
    
    @Test
    void testDeleteBook_ExistingBook_ShouldDelete() {
        Long bookId = 1L;
        
        when(bookRepository.existsById(bookId)).thenReturn(true);
        
        bookService.deleteBook(bookId);
        
        verify(bookRepository, times(1)).deleteById(bookId);
    }
    
    @Test
    void testDeleteBook_NonExistentBook_ShouldThrowException() {
        Long bookId = 999L;
        
        when(bookRepository.existsById(bookId)).thenReturn(false);
        
        assertThrows(RuntimeException.class, () -> {
            bookService.deleteBook(bookId);
        });
    }
    
    @Test
    void testSearchByAuthor_ShouldReturnMatchingBooks() {
        Book book = Book.builder()
                .id(1L)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .build();
        
        when(bookRepository.findByAuthor("Bruce Eckel")).thenReturn(Arrays.asList(book));
        
        List<BookResponseDTO> books = bookService.searchByAuthor("Bruce Eckel");
        
        assertEquals(1, books.size());
        assertEquals("Bruce Eckel", books.get(0).getAuthor());
    }
    
    @Test
    void testSearchByCategory_ShouldReturnMatchingBooks() {
        Book book = Book.builder()
                .id(1L)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .category("编程")
                .build();
        
        when(bookRepository.findByCategory("编程")).thenReturn(Arrays.asList(book));
        
        List<BookResponseDTO> books = bookService.searchByCategory("编程");
        
        assertEquals(1, books.size());
        assertEquals("编程", books.get(0).getCategory());
    }
}
