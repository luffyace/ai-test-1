package com.example.bookcatalog.converter;

import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.dto.CreateBookRequest;
import com.example.bookcatalog.dto.UpdateBookRequest;
import com.example.bookcatalog.model.Book;
import org.springframework.stereotype.Component;

@Component
public class BookConverter {

    public Book toEntity(CreateBookRequest request) {
        return Book.builder()
                .isbn(request.getIsbn())
                .title(request.getTitle())
                .author(request.getAuthor())
                .publisher(request.getPublisher())
                .publishYear(request.getPublishYear())
                .price(request.getPrice())
                .category(request.getCategory())
                .description(request.getDescription())
                .build();
    }

    public void updateEntity(Book book, UpdateBookRequest request) {
        if (request.getIsbn() != null) {
            book.setIsbn(request.getIsbn());
        }
        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor());
        }
        if (request.getPublisher() != null) {
            book.setPublisher(request.getPublisher());
        }
        if (request.getPublishYear() != null) {
            book.setPublishYear(request.getPublishYear());
        }
        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }
        if (request.getCategory() != null) {
            book.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            book.setDescription(request.getDescription());
        }
    }

    public BookResponse toResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .publishYear(book.getPublishYear())
                .price(book.getPrice())
                .category(book.getCategory())
                .description(book.getDescription())
                .createdTime(book.getCreatedTime())
                .updatedTime(book.getUpdatedTime())
                .build();
    }
}
