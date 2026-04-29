package com.ai.bookcatalog;

import com.ai.bookcatalog.dto.BookRequestDTO;
import com.ai.bookcatalog.dto.BookResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BookCatalogApplicationIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testCreateBook_ShouldReturnCreatedBook() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        requestDTO.setPublisher("机械工业出版社");
        requestDTO.setCategory("编程");
        
        ResponseEntity<BookResponseDTO> response = restTemplate.postForEntity(
                "/api/books", requestDTO, BookResponseDTO.class);
        
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Java编程思想", response.getBody().getTitle());
        assertNotNull(response.getBody().getId());
    }
    
    @Test
    void testGetBookById_ShouldReturnBook() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        
        ResponseEntity<BookResponseDTO> createResponse = restTemplate.postForEntity(
                "/api/books", requestDTO, BookResponseDTO.class);
        
        Long bookId = createResponse.getBody().getId();
        
        ResponseEntity<BookResponseDTO> getResponse = restTemplate.getForEntity(
                "/api/books/" + bookId, BookResponseDTO.class);
        
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals(bookId, getResponse.getBody().getId());
        assertEquals("Java编程思想", getResponse.getBody().getTitle());
    }
    
    @Test
    void testGetAllBooks_ShouldReturnAllBooks() {
        BookRequestDTO book1 = new BookRequestDTO();
        book1.setTitle("Java编程思想");
        book1.setAuthor("Bruce Eckel");
        book1.setIsbn("978-7-111-12345-6");
        book1.setPrice(99.9);
        
        BookRequestDTO book2 = new BookRequestDTO();
        book2.setTitle("深入理解Java虚拟机");
        book2.setAuthor("周志明");
        book2.setIsbn("978-7-111-23456-7");
        book2.setPrice(89.9);
        
        restTemplate.postForEntity("/api/books", book1, BookResponseDTO.class);
        restTemplate.postForEntity("/api/books", book2, BookResponseDTO.class);
        
        ResponseEntity<BookResponseDTO[]> response = restTemplate.getForEntity(
                "/api/books", BookResponseDTO[].class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length >= 2);
    }
    
    @Test
    void testUpdateBook_ShouldReturnUpdatedBook() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        
        ResponseEntity<BookResponseDTO> createResponse = restTemplate.postForEntity(
                "/api/books", requestDTO, BookResponseDTO.class);
        
        Long bookId = createResponse.getBody().getId();
        
        BookRequestDTO updateRequest = new BookRequestDTO();
        updateRequest.setTitle("Java编程思想（第4版）");
        updateRequest.setAuthor("Bruce Eckel");
        updateRequest.setIsbn("978-7-111-12345-6");
        updateRequest.setPrice(109.9);
        
        HttpEntity<BookRequestDTO> updateEntity = new HttpEntity<>(updateRequest);
        ResponseEntity<BookResponseDTO> updateResponse = restTemplate.exchange(
                "/api/books/" + bookId, HttpMethod.PUT, updateEntity, BookResponseDTO.class);
        
        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertEquals("Java编程思想（第4版）", updateResponse.getBody().getTitle());
        assertEquals(109.9, updateResponse.getBody().getPrice());
    }
    
    @Test
    void testDeleteBook_ShouldDeleteBook() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        
        ResponseEntity<BookResponseDTO> createResponse = restTemplate.postForEntity(
                "/api/books", requestDTO, BookResponseDTO.class);
        
        Long bookId = createResponse.getBody().getId();
        
        restTemplate.delete("/api/books/" + bookId);
        
        ResponseEntity<BookResponseDTO> getResponse = restTemplate.getForEntity(
                "/api/books/" + bookId, BookResponseDTO.class);
        
        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }
    
    @Test
    void testSearchByAuthor_ShouldReturnMatchingBooks() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        
        restTemplate.postForEntity("/api/books", requestDTO, BookResponseDTO.class);
        
        ResponseEntity<BookResponseDTO[]> response = restTemplate.getForEntity(
                "/api/books/search/author/Bruce Eckel", BookResponseDTO[].class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length >= 1);
        assertEquals("Bruce Eckel", response.getBody()[0].getAuthor());
    }
    
    @Test
    void testSearchByCategory_ShouldReturnMatchingBooks() {
        BookRequestDTO requestDTO = new BookRequestDTO();
        requestDTO.setTitle("Java编程思想");
        requestDTO.setAuthor("Bruce Eckel");
        requestDTO.setIsbn("978-7-111-12345-6");
        requestDTO.setPrice(99.9);
        requestDTO.setCategory("编程");
        
        restTemplate.postForEntity("/api/books", requestDTO, BookResponseDTO.class);
        
        ResponseEntity<BookResponseDTO[]> response = restTemplate.getForEntity(
                "/api/books/search/category/编程", BookResponseDTO[].class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length >= 1);
        assertEquals("编程", response.getBody()[0].getCategory());
    }
}
