package com.ai.bookcatalog.controller;

import com.ai.bookcatalog.dto.BookRequestDTO;
import com.ai.bookcatalog.dto.BookResponseDTO;
import com.ai.bookcatalog.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private BookService bookService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private BookRequestDTO validBookRequest;
    private BookResponseDTO sampleBookResponse;
    
    @BeforeEach
    void setUp() {
        validBookRequest = new BookRequestDTO();
        validBookRequest.setTitle("Java编程思想");
        validBookRequest.setAuthor("Bruce Eckel");
        validBookRequest.setIsbn("978-7-111-12345-6");
        validBookRequest.setPrice(99.9);
        validBookRequest.setPublisher("机械工业出版社");
        validBookRequest.setPublishedDate(LocalDate.of(2007, 6, 1));
        validBookRequest.setCategory("编程");
        validBookRequest.setDescription("Java经典著作");
        
        sampleBookResponse = BookResponseDTO.builder()
                .id(1L)
                .title("Java编程思想")
                .author("Bruce Eckel")
                .isbn("978-7-111-12345-6")
                .price(99.9)
                .publisher("机械工业出版社")
                .publishedDate(LocalDate.of(2007, 6, 1))
                .category("编程")
                .description("Java经典著作")
                .build();
    }
    
    @Test
    void testCreateBook_ValidRequest_ShouldReturnCreatedBook() throws Exception {
        when(bookService.createBook(any(BookRequestDTO.class))).thenReturn(sampleBookResponse);
        
        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Java编程思想"))
                .andExpect(jsonPath("$.author").value("Bruce Eckel"));
        
        verify(bookService, times(1)).createBook(any(BookRequestDTO.class));
    }
    
    @Test
    void testCreateBook_InvalidRequest_ShouldReturnBadRequest() throws Exception {
        BookRequestDTO invalidRequest = new BookRequestDTO();
        
        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetBookById_ExistingBook_ShouldReturnBook() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(sampleBookResponse);
        
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Java编程思想"));
        
        verify(bookService, times(1)).getBookById(1L);
    }
    
    @Test
    void testGetBookById_NonExistentBook_ShouldReturnNotFound() throws Exception {
        when(bookService.getBookById(999L)).thenThrow(new RuntimeException("图书不存在，ID: 999"));
        
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void testGetAllBooks_ShouldReturnAllBooks() throws Exception {
        List<BookResponseDTO> books = Arrays.asList(sampleBookResponse);
        when(bookService.getAllBooks()).thenReturn(books);
        
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("Java编程思想"));
        
        verify(bookService, times(1)).getAllBooks();
    }
    
    @Test
    void testUpdateBook_ValidRequest_ShouldReturnUpdatedBook() throws Exception {
        when(bookService.updateBook(eq(1L), any(BookRequestDTO.class))).thenReturn(sampleBookResponse);
        
        mockMvc.perform(put("/api/books/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
        
        verify(bookService, times(1)).updateBook(eq(1L), any(BookRequestDTO.class));
    }
    
    @Test
    void testUpdateBook_NonExistentBook_ShouldReturnNotFound() throws Exception {
        when(bookService.updateBook(eq(999L), any(BookRequestDTO.class)))
                .thenThrow(new RuntimeException("图书不存在，ID: 999"));
        
        mockMvc.perform(put("/api/books/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookRequest)))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void testDeleteBook_ExistingBook_ShouldReturnNoContent() throws Exception {
        doNothing().when(bookService).deleteBook(1L);
        
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
        
        verify(bookService, times(1)).deleteBook(1L);
    }
    
    @Test
    void testDeleteBook_NonExistentBook_ShouldReturnNotFound() throws Exception {
        doThrow(new RuntimeException("图书不存在，ID: 999"))
                .when(bookService).deleteBook(999L);
        
        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void testSearchByAuthor_ShouldReturnMatchingBooks() throws Exception {
        List<BookResponseDTO> books = Arrays.asList(sampleBookResponse);
        when(bookService.searchByAuthor("Bruce Eckel")).thenReturn(books);
        
        mockMvc.perform(get("/api/books/search/author/Bruce Eckel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("Bruce Eckel"));
        
        verify(bookService, times(1)).searchByAuthor("Bruce Eckel");
    }
    
    @Test
    void testSearchByCategory_ShouldReturnMatchingBooks() throws Exception {
        List<BookResponseDTO> books = Arrays.asList(sampleBookResponse);
        when(bookService.searchByCategory("编程")).thenReturn(books);
        
        mockMvc.perform(get("/api/books/search/category/编程"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("编程"));
        
        verify(bookService, times(1)).searchByCategory("编程");
    }
}
