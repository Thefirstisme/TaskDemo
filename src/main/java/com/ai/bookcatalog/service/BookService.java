package com.ai.bookcatalog.service;

import com.ai.bookcatalog.dto.BookRequestDTO;
import com.ai.bookcatalog.dto.BookResponseDTO;
import java.util.List;

public interface BookService {
    
    BookResponseDTO createBook(BookRequestDTO requestDTO);
    
    BookResponseDTO getBookById(Long id);
    
    List<BookResponseDTO> getAllBooks();
    
    BookResponseDTO updateBook(Long id, BookRequestDTO requestDTO);
    
    void deleteBook(Long id);
    
    List<BookResponseDTO> searchByAuthor(String author);
    
    List<BookResponseDTO> searchByCategory(String category);
}
