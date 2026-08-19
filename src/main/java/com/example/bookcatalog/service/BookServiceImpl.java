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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookConverter bookConverter;

    @Override
    @Transactional
    public BookResponse createBook(CreateBookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new IsbnAlreadyExistsException(request.getIsbn());
        }
        Book book = bookConverter.toEntity(request);
        Book saved = bookRepository.save(book);
        return bookConverter.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = findBookOrThrow(id);
        return bookConverter.toResponse(book);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> listBooks(int page, int size, String title, String author, String isbn) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdTime"));
        Page<Book> bookPage;

        boolean hasTitle = title != null && !title.trim().isEmpty();
        boolean hasAuthor = author != null && !author.trim().isEmpty();
        boolean hasIsbn = isbn != null && !isbn.trim().isEmpty();

        if (hasTitle && hasAuthor && hasIsbn) {
            bookPage = bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndIsbn(
                    title, author, isbn, pageable);
        } else if (hasTitle && hasAuthor) {
            bookPage = bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(
                    title, author, pageable);
        } else if (hasTitle && hasIsbn) {
            bookPage = bookRepository.findByTitleContainingIgnoreCaseAndIsbn(
                    title, isbn, pageable);
        } else if (hasAuthor && hasIsbn) {
            bookPage = bookRepository.findByAuthorContainingIgnoreCaseAndIsbn(
                    author, isbn, pageable);
        } else if (hasTitle) {
            bookPage = bookRepository.findByTitleContainingIgnoreCase(title, pageable);
        } else if (hasAuthor) {
            bookPage = bookRepository.findByAuthorContainingIgnoreCase(author, pageable);
        } else if (hasIsbn) {
            bookPage = bookRepository.findByIsbn(isbn, pageable);
        } else {
            bookPage = bookRepository.findAll(pageable);
        }

        Page<BookResponse> responsePage = bookPage.map(bookConverter::toResponse);
        return PageResponse.of(responsePage);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, UpdateBookRequest request) {
        Book book = findBookOrThrow(id);

        if (request.getIsbn() != null && !request.getIsbn().equals(book.getIsbn())) {
            if (bookRepository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
                throw new IsbnAlreadyExistsException(request.getIsbn());
            }
        }

        bookConverter.updateEntity(book, request);
        Book saved = bookRepository.save(book);
        return bookConverter.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookOrThrow(id);
        book.setDeleted(true);
        bookRepository.save(book);
    }

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }
}
