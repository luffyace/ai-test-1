package com.example.bookcatalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookRequest {

    @NotBlank(message = "ISBN is required")
    @Size(max = 32, message = "ISBN must not exceed 32 characters")
    private String isbn;

    @NotBlank(message = "Title is required")
    @Size(max = 256, message = "Title must not exceed 256 characters")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 128, message = "Author must not exceed 128 characters")
    private String author;

    @Size(max = 128, message = "Publisher must not exceed 128 characters")
    private String publisher;

    private Integer publishYear;

    @DecimalMin(value = "0.0", message = "Price must not be negative")
    private BigDecimal price;

    @Size(max = 64, message = "Category must not exceed 64 characters")
    private String category;

    private String description;
}
