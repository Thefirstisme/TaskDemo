package com.ai.bookcatalog.repository;

import com.ai.bookcatalog.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    
    Book save(Book book);
    
    Optional<Book> findById(Long id);
    
    List<Book> findAll();
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
    
    List<Book> findByAuthor(String author);
    
    List<Book> findByCategory(String category);
}
