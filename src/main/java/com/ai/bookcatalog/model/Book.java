package com.ai.bookcatalog.model;

import lombok.Builder;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;

@Data
@Builder
public class Book {
    
    private Long id;
    
    @NotBlank(message = "书名不能为空")
    private String title;
    
    @NotBlank(message = "作者不能为空")
    private String author;
    
    @NotNull(message = "ISBN不能为空")
    private String isbn;
    
    @Min(value = 0, message = "价格必须大于等于0")
    private Double price;
    
    private String publisher;
    
    private LocalDate publishedDate;
    
    private String category;
    
    private String description;
}
