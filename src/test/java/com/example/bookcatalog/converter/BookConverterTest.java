package com.example.bookcatalog.converter;

import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.dto.CreateBookRequest;
import com.example.bookcatalog.dto.UpdateBookRequest;
import com.example.bookcatalog.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BookConverterTest {

    private BookConverter bookConverter;

    @BeforeEach
    void setUp() {
        bookConverter = new BookConverter();
    }

    @Test
    void toEntity_shouldMapAllFields() {
        CreateBookRequest request = CreateBookRequest.builder()
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .publisher("Addison-Wesley")
                .publishYear(2018)
                .price(new BigDecimal("45.99"))
                .category("Programming")
                .description("Best practices for Java platform")
                .build();

        Book book = bookConverter.toEntity(request);

        assertEquals("978-0-13-468599-1", book.getIsbn());
        assertEquals("Effective Java", book.getTitle());
        assertEquals("Joshua Bloch", book.getAuthor());
        assertEquals("Addison-Wesley", book.getPublisher());
        assertEquals(2018, book.getPublishYear());
        assertEquals(new BigDecimal("45.99"), book.getPrice());
        assertEquals("Programming", book.getCategory());
        assertEquals("Best practices for Java platform", book.getDescription());
    }

    @Test
    void toEntity_shouldHandleNullOptionalFields() {
        CreateBookRequest request = CreateBookRequest.builder()
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .build();

        Book book = bookConverter.toEntity(request);

        assertEquals("978-0-13-468599-1", book.getIsbn());
        assertEquals("Effective Java", book.getTitle());
        assertEquals("Joshua Bloch", book.getAuthor());
        assertNull(book.getPublisher());
        assertNull(book.getPublishYear());
        assertNull(book.getPrice());
        assertNull(book.getCategory());
        assertNull(book.getDescription());
    }

    @Test
    void toResponse_shouldMapAllFields() {
        LocalDateTime now = LocalDateTime.now();
        Book book = Book.builder()
                .id(1L)
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .publisher("Addison-Wesley")
                .publishYear(2018)
                .price(new BigDecimal("45.99"))
                .category("Programming")
                .description("Best practices")
                .createdTime(now)
                .updatedTime(now)
                .build();

        BookResponse response = bookConverter.toResponse(book);

        assertEquals(1L, response.getId());
        assertEquals("978-0-13-468599-1", response.getIsbn());
        assertEquals("Effective Java", response.getTitle());
        assertEquals("Joshua Bloch", response.getAuthor());
        assertEquals("Addison-Wesley", response.getPublisher());
        assertEquals(2018, response.getPublishYear());
        assertEquals(new BigDecimal("45.99"), response.getPrice());
        assertEquals("Programming", response.getCategory());
        assertEquals("Best practices", response.getDescription());
        assertEquals(now, response.getCreatedTime());
        assertEquals(now, response.getUpdatedTime());
    }

    @Test
    void updateEntity_shouldUpdateOnlyNonNullFields() {
        Book book = Book.builder()
                .id(1L)
                .isbn("old-isbn")
                .title("Old Title")
                .author("Old Author")
                .publisher("Old Publisher")
                .publishYear(2000)
                .price(new BigDecimal("10.00"))
                .category("Old Category")
                .description("Old Description")
                .build();

        UpdateBookRequest request = UpdateBookRequest.builder()
                .title("New Title")
                .price(new BigDecimal("20.00"))
                .build();

        bookConverter.updateEntity(book, request);

        assertEquals("old-isbn", book.getIsbn());
        assertEquals("New Title", book.getTitle());
        assertEquals("Old Author", book.getAuthor());
        assertEquals("Old Publisher", book.getPublisher());
        assertEquals(2000, book.getPublishYear());
        assertEquals(new BigDecimal("20.00"), book.getPrice());
        assertEquals("Old Category", book.getCategory());
        assertEquals("Old Description", book.getDescription());
    }

    @Test
    void updateEntity_shouldUpdateAllFieldsWhenAllProvided() {
        Book book = Book.builder()
                .id(1L)
                .isbn("old-isbn")
                .title("Old Title")
                .author("Old Author")
                .build();

        UpdateBookRequest request = UpdateBookRequest.builder()
                .isbn("new-isbn")
                .title("New Title")
                .author("New Author")
                .publisher("New Publisher")
                .publishYear(2024)
                .price(new BigDecimal("30.00"))
                .category("New Category")
                .description("New Description")
                .build();

        bookConverter.updateEntity(book, request);

        assertEquals("new-isbn", book.getIsbn());
        assertEquals("New Title", book.getTitle());
        assertEquals("New Author", book.getAuthor());
        assertEquals("New Publisher", book.getPublisher());
        assertEquals(2024, book.getPublishYear());
        assertEquals(new BigDecimal("30.00"), book.getPrice());
        assertEquals("New Category", book.getCategory());
        assertEquals("New Description", book.getDescription());
    }
}
