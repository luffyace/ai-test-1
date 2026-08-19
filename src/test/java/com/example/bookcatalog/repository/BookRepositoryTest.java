package com.example.bookcatalog.repository;

import com.example.bookcatalog.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    private Book createBook(String isbn, String title, String author) {
        return Book.builder()
                .isbn(isbn)
                .title(title)
                .author(author)
                .deleted(false)
                .build();
    }

    @Test
    void findByIsbn_shouldReturnBook() {
        bookRepository.save(createBook("isbn-1", "Book One", "Author A"));

        Optional<Book> found = bookRepository.findByIsbn("isbn-1");

        assertTrue(found.isPresent());
        assertEquals("Book One", found.get().getTitle());
    }

    @Test
    void findByIsbn_shouldReturnEmptyWhenNotFound() {
        Optional<Book> found = bookRepository.findByIsbn("nonexistent");
        assertFalse(found.isPresent());
    }

    @Test
    void existsByIsbn_shouldReturnTrue() {
        bookRepository.save(createBook("isbn-1", "Book One", "Author A"));

        assertTrue(bookRepository.existsByIsbn("isbn-1"));
    }

    @Test
    void existsByIsbn_shouldReturnFalse() {
        assertFalse(bookRepository.existsByIsbn("nonexistent"));
    }

    @Test
    void existsByIsbnAndIdNot_shouldDetectConflict() {
        Book saved = bookRepository.save(createBook("isbn-1", "Book One", "Author A"));

        assertTrue(bookRepository.existsByIsbnAndIdNot("isbn-1", 999L));
        assertFalse(bookRepository.existsByIsbnAndIdNot("isbn-1", saved.getId()));
    }

    @Test
    void findByTitleContainingIgnoreCase_shouldFilter() {
        bookRepository.save(createBook("isbn-1", "Effective Java", "Author A"));
        bookRepository.save(createBook("isbn-2", "Clean Code", "Author B"));

        Page<Book> result = bookRepository.findByTitleContainingIgnoreCase(
                "effective", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("Effective Java", result.getContent().get(0).getTitle());
    }

    @Test
    void findByAuthorContainingIgnoreCase_shouldFilter() {
        bookRepository.save(createBook("isbn-1", "Book A", "Joshua Bloch"));
        bookRepository.save(createBook("isbn-2", "Book B", "Martin Fowler"));

        Page<Book> result = bookRepository.findByAuthorContainingIgnoreCase(
                "joshua", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findByIsbn_pageable_shouldFilter() {
        bookRepository.save(createBook("isbn-1", "Book A", "Author A"));
        bookRepository.save(createBook("isbn-2", "Book B", "Author B"));

        Page<Book> result = bookRepository.findByIsbn("isbn-1", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void softDeletedBooks_shouldBeFiltered() {
        Book book = createBook("isbn-1", "Book A", "Author A");
        bookRepository.save(book);

        book.setDeleted(true);
        bookRepository.save(book);

        Page<Book> result = bookRepository.findAll(PageRequest.of(0, 10));
        assertEquals(0, result.getTotalElements());

        Optional<Book> found = bookRepository.findByIsbn("isbn-1");
        assertFalse(found.isPresent());
    }

    @Test
    void findAll_shouldReturnPagedResults() {
        for (int i = 1; i <= 15; i++) {
            bookRepository.save(createBook("isbn-" + i, "Book " + i, "Author " + i));
        }

        Page<Book> page0 = bookRepository.findAll(PageRequest.of(0, 10));
        assertEquals(10, page0.getContent().size());
        assertEquals(15, page0.getTotalElements());
        assertEquals(2, page0.getTotalPages());

        Page<Book> page1 = bookRepository.findAll(PageRequest.of(1, 10));
        assertEquals(5, page1.getContent().size());
    }
}
