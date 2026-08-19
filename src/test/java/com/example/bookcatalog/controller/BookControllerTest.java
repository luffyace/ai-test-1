package com.example.bookcatalog.controller;

import com.example.bookcatalog.common.PageResponse;
import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.exception.BookNotFoundException;
import com.example.bookcatalog.exception.IsbnAlreadyExistsException;
import com.example.bookcatalog.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    private BookResponse sampleResponse() {
        return BookResponse.builder()
                .id(1L)
                .isbn("978-0-13-468599-1")
                .title("Effective Java")
                .author("Joshua Bloch")
                .publisher("Addison-Wesley")
                .publishYear(2018)
                .price(new BigDecimal("45.99"))
                .category("Programming")
                .description("Best practices")
                .createdTime(LocalDateTime.of(2026, 1, 1, 10, 0))
                .updatedTime(LocalDateTime.of(2026, 1, 1, 10, 0))
                .build();
    }

    @Test
    void createBook_shouldReturn201() throws Exception {
        when(bookService.createBook(any())).thenReturn(sampleResponse());

        String body = "{\"isbn\":\"978-0-13-468599-1\",\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\"}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("978-0-13-468599-1"))
                .andExpect(jsonPath("$.title").value("Effective Java"));
    }

    @Test
    void createBook_shouldReturn400WhenIsbnMissing() throws Exception {
        String body = "{\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\"}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBook_shouldReturn400WhenTitleMissing() throws Exception {
        String body = "{\"isbn\":\"978-0-13-468599-1\",\"author\":\"Joshua Bloch\"}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBook_shouldReturn400WhenAuthorMissing() throws Exception {
        String body = "{\"isbn\":\"978-0-13-468599-1\",\"title\":\"Effective Java\"}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBook_shouldReturn409WhenIsbnConflict() throws Exception {
        when(bookService.createBook(any())).thenThrow(new IsbnAlreadyExistsException("978-0-13-468599-1"));

        String body = "{\"isbn\":\"978-0-13-468599-1\",\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\"}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("ISBN already exists: 978-0-13-468599-1"));
    }

    @Test
    void createBook_shouldReturn400WhenPriceNegative() throws Exception {
        String body = "{\"isbn\":\"978-0-13-468599-1\",\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"price\":-10}";

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getBookById_shouldReturn200() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("978-0-13-468599-1"));
    }

    @Test
    void getBookById_shouldReturn404() throws Exception {
        when(bookService.getBookById(99L)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 99"));
    }

    @Test
    void listBooks_shouldReturn200() throws Exception {
        PageResponse<BookResponse> pageResponse = PageResponse.<BookResponse>builder()
                .content(Collections.singletonList(sampleResponse()))
                .totalElements(1)
                .totalPages(1)
                .page(0)
                .size(10)
                .build();

        when(bookService.listBooks(eq(0), eq(10), isNull(), isNull(), isNull()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void listBooks_shouldPassFilterParams() throws Exception {
        PageResponse<BookResponse> pageResponse = PageResponse.<BookResponse>builder()
                .content(Collections.singletonList(sampleResponse()))
                .totalElements(1)
                .totalPages(1)
                .page(0)
                .size(5)
                .build();

        when(bookService.listBooks(eq(0), eq(5), eq("Effective"), eq("Joshua"), eq("978-0-13-468599-1")))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/books")
                        .param("page", "0")
                        .param("size", "5")
                        .param("title", "Effective")
                        .param("author", "Joshua")
                        .param("isbn", "978-0-13-468599-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Effective Java"));
    }

    @Test
    void updateBook_shouldReturn200() throws Exception {
        BookResponse updatedResponse = BookResponse.builder()
                .id(1L)
                .title("Updated Title")
                .build();
        when(bookService.updateBook(eq(1L), any())).thenReturn(updatedResponse);

        String body = "{\"title\":\"Updated Title\"}";

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    void updateBook_shouldReturn404() throws Exception {
        when(bookService.updateBook(eq(99L), any())).thenThrow(new BookNotFoundException(99L));

        String body = "{\"title\":\"Updated\"}";

        mockMvc.perform(put("/api/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBook_shouldReturn409WhenIsbnConflict() throws Exception {
        when(bookService.updateBook(eq(1L), any())).thenThrow(new IsbnAlreadyExistsException("conflict-isbn"));

        String body = "{\"isbn\":\"conflict-isbn\"}";

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteBook_shouldReturn204() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteBook_shouldReturn404() throws Exception {
        doThrow(new BookNotFoundException(99L)).when(bookService).deleteBook(99L);

        mockMvc.perform(delete("/api/books/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBook_shouldReturn400WhenBodyInvalid() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
