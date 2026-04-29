package com.ai.bookcatalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookResponseDTO {
    
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Double price;
    private String publisher;
    private LocalDate publishedDate;
    private String category;
    private String description;
    
    private List<String> errors;
}
