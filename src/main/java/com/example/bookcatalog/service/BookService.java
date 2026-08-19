package com.example.bookcatalog.service;

import com.example.bookcatalog.common.PageResponse;
import com.example.bookcatalog.dto.BookResponse;
import com.example.bookcatalog.dto.CreateBookRequest;
import com.example.bookcatalog.dto.UpdateBookRequest;

public interface BookService {

    BookResponse createBook(CreateBookRequest request);

    BookResponse getBookById(Long id);

    PageResponse<BookResponse> listBooks(int page, int size, String title, String author, String isbn);

    BookResponse updateBook(Long id, UpdateBookRequest request);

    void deleteBook(Long id);
}
