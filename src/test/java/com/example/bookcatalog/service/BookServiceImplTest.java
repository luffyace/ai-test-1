package com.example.bookcatalog.service;

import com.example.bookcatalog.common.PageResponse;
import com.example.bookcatalog.converter.BookConverter;
import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.dto.CreateBookRequest;
import com.example.bookcatalog.dto.UpdateBookRequest;
import com.example.bookcatalog.exception.BookNotFoundException;
import com.example.bookcatalog.exception.IsbnAlreadyExistsException;
import com.example.bookcatalog.model.Book;
import com.example.bookcatalog.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookConverter bookConverter;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book sampleBook;
    private BookResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder()
                .id(1L)
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .publisher("Addison-Wesley")
                .publishYear(2018)
                .price(new BigDecimal("45.99"))
                .category("Programming")
                .description("Best practices")
                .createdTime(LocalDateTime.now())
                .updatedTime(LocalDateTime.now())
                .deleted(false)
                .build();

        sampleResponse = BookResponse.builder()
                .id(1L)
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .build();
    }

    @Test
    void createBook_shouldSucceed() {
        CreateBookRequest request = CreateBookRequest.builder()
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .build();

        when(bookRepository.existsByIsbn("978-0-13-468599-1")).thenReturn(false);
        when(bookConverter.toEntity(request)).thenReturn(sampleBook);
        when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        BookResponse result = bookService.createBook(request);

        assertNotNull(result);
        assertEquals("978-0-13-468599-1", result.getIsbn());
        verify(bookRepository).save(sampleBook);
    }

    @Test
    void createBook_shouldThrowWhenIsbnExists() {
        CreateBookRequest request = CreateBookRequest.builder()
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .build();

        when(bookRepository.existsByIsbn("978-0-13-468599-1")).thenReturn(true);

        assertThrows(IsbnAlreadyExistsException.class, () -> bookService.createBook(request));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void getBookById_shouldSucceed() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        BookResponse result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getBookById_shouldThrowWhenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(99L));
    }

    @Test
    void listBooks_shouldReturnPagedResults() {
        Page<Book> page = new PageImpl<>(Collections.singletonList(sampleBook));
        when(bookRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        PageResponse<BookResponse> result = bookService.listBooks(0, 10, null, null, null);

        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void listBooks_shouldFilterByTitle() {
        Page<Book> page = new PageImpl<>(Collections.singletonList(sampleBook));
        when(bookRepository.findByTitleContainingIgnoreCase(eq("Effective"), any(Pageable.class)))
                .thenReturn(page);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        PageResponse<BookResponse> result = bookService.listBooks(0, 10, "Effective", null, null);

        assertEquals(1, result.getContent().size());
    }

    @Test
    void listBooks_shouldFilterByAuthor() {
        Page<Book> page = new PageImpl<>(Collections.singletonList(sampleBook));
        when(bookRepository.findByAuthorContainingIgnoreCase(eq("Joshua"), any(Pageable.class)))
                .thenReturn(page);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        PageResponse<BookResponse> result = bookService.listBooks(0, 10, null, "Joshua", null);

        assertEquals(1, result.getContent().size());
    }

    @Test
    void listBooks_shouldFilterByIsbn() {
        Page<Book> page = new PageImpl<>(Collections.singletonList(sampleBook));
        when(bookRepository.findByIsbn(eq("978-0-13-468599-1"), any(Pageable.class)))
                .thenReturn(page);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        PageResponse<BookResponse> result = bookService.listBooks(0, 10, null, null, "978-0-13-468599-1");

        assertEquals(1, result.getContent().size());
    }

    @Test
    void listBooks_shouldFilterByTitleAndAuthor() {
        Page<Book> page = new PageImpl<>(Collections.singletonList(sampleBook));
        when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
                eq("Effective"), eq("Joshua"), any(Pageable.class))).thenReturn(page);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        PageResponse<BookResponse> result = bookService.listBooks(0, 10, "Effective", "Joshua", null);

        assertEquals(1, result.getContent().size());
    }

    @Test
    void listBooks_shouldReturnEmptyWhenNoMatch() {
        Page<Book> emptyPage = new PageImpl<>(Collections.emptyList());
        when(bookRepository.findByTitleContainingIgnoreCase(eq("nonexistent"), any(Pageable.class)))
                .thenReturn(emptyPage);

        PageResponse<BookResponse> result = bookService.listBooks(0, 10, "nonexistent", null, null);

        assertEquals(0, result.getContent().size());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void updateBook_shouldSucceed() {
        UpdateBookRequest request = UpdateBookRequest.builder()
                .title("Updated Title")
                .build();

        Book updatedBook = Book.builder()
                .id(1L)
                .isbn("978-0-13-468599-1")
                .title("Updated Title")
                .author("Joshua Bloch")
                .build();

        BookResponse updatedResponse = BookResponse.builder()
                .id(1L)
                .title("Updated Title")
                .build();

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(sampleBook)).thenReturn(updatedBook);
        when(bookConverter.toResponse(updatedBook)).thenReturn(updatedResponse);

        BookResponse result = bookService.updateBook(1L, request);

        assertEquals("Updated Title", result.getTitle());
    }

    @Test
    void updateBook_shouldThrowWhenNotFound() {
        UpdateBookRequest request = UpdateBookRequest.builder().title("New").build();
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.updateBook(99L, request));
    }

    @Test
    void updateBook_shouldThrowWhenIsbnConflict() {
        UpdateBookRequest request = UpdateBookRequest.builder()
                .isbn("existing-isbn")
                .build();

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.existsByIsbnAndIdNot("existing-isbn", 1L)).thenReturn(true);

        assertThrows(IsbnAlreadyExistsException.class, () -> bookService.updateBook(1L, request));
    }

    @Test
    void updateBook_shouldAllowSameIsbn() {
        UpdateBookRequest request = UpdateBookRequest.builder()
                .isbn("978-0-13-468599-1")
                .title("New Title")
                .build();

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
        when(bookConverter.toResponse(sampleBook)).thenReturn(sampleResponse);

        BookResponse result = bookService.updateBook(1L, request);

        assertNotNull(result);
        verify(bookRepository, never()).existsByIsbnAndIdNot(anyString(), anyLong());
    }

    @Test
    void deleteBook_shouldSucceed() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        bookService.deleteBook(1L);

        assertTrue(sampleBook.getDeleted());
        verify(bookRepository).save(sampleBook);
    }

    @Test
    void deleteBook_shouldThrowWhenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(99L));
    }
}
