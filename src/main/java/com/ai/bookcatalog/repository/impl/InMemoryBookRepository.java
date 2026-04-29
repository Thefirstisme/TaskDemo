package com.ai.bookcatalog.repository.impl;

import com.ai.bookcatalog.model.Book;
import com.ai.bookcatalog.repository.BookRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryBookRepository implements BookRepository {
    
    private final Map<Long, Book> bookStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    @Override
    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idGenerator.getAndIncrement());
        }
        bookStore.put(book.getId(), book);
        return book;
    }
    
    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(bookStore.get(id));
    }
    
    @Override
    public List<Book> findAll() {
        return new ArrayList<>(bookStore.values());
    }
    
    @Override
    public void deleteById(Long id) {
        bookStore.remove(id);
    }
    
    @Override
    public boolean existsById(Long id) {
        return bookStore.containsKey(id);
    }
    
    @Override
    public List<Book> findByAuthor(String author) {
        return bookStore.values().stream()
                .filter(book -> book.getAuthor().equalsIgnoreCase(author))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Book> findByCategory(String category) {
        return bookStore.values().stream()
                .filter(book -> book.getCategory() != null && 
                        book.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }
}
