package com.ai.bookcatalog.service.impl;

import com.ai.bookcatalog.dto.BookRequestDTO;
import com.ai.bookcatalog.dto.BookResponseDTO;
import com.ai.bookcatalog.model.Book;
import com.ai.bookcatalog.repository.BookRepository;
import com.ai.bookcatalog.service.BookService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {
    
    private final BookRepository bookRepository;
    
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    @Override
    public BookResponseDTO createBook(BookRequestDTO requestDTO) {
        Book book = convertToEntity(requestDTO);
        Book savedBook = bookRepository.save(book);
        return convertToResponseDTO(savedBook);
    }
    
    @Override
    public BookResponseDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图书不存在，ID: " + id));
        return convertToResponseDTO(book);
    }
    
    @Override
    public List<BookResponseDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public BookResponseDTO updateBook(Long id, BookRequestDTO requestDTO) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图书不存在，ID: " + id));
        
        existingBook.setTitle(requestDTO.getTitle());
        existingBook.setAuthor(requestDTO.getAuthor());
        existingBook.setIsbn(requestDTO.getIsbn());
        existingBook.setPrice(requestDTO.getPrice());
        existingBook.setPublisher(requestDTO.getPublisher());
        existingBook.setPublishedDate(requestDTO.getPublishedDate());
        existingBook.setCategory(requestDTO.getCategory());
        existingBook.setDescription(requestDTO.getDescription());
        
        Book updatedBook = bookRepository.save(existingBook);
        return convertToResponseDTO(updatedBook);
    }
    
    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("图书不存在，ID: " + id);
        }
        bookRepository.deleteById(id);
    }
    
    @Override
    public List<BookResponseDTO> searchByAuthor(String author) {
        return bookRepository.findByAuthor(author).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BookResponseDTO> searchByCategory(String category) {
        return bookRepository.findByCategory(category).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    private Book convertToEntity(BookRequestDTO dto) {
        return Book.builder()
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .isbn(dto.getIsbn())
                .price(dto.getPrice())
                .publisher(dto.getPublisher())
                .publishedDate(dto.getPublishedDate())
                .category(dto.getCategory())
                .description(dto.getDescription())
                .build();
    }
    
    private BookResponseDTO convertToResponseDTO(Book book) {
        return BookResponseDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .price(book.getPrice())
                .publisher(book.getPublisher())
                .publishedDate(book.getPublishedDate())
                .category(book.getCategory())
                .description(book.getDescription())
                .build();
    }
}
