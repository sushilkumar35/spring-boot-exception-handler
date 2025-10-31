package com.example.controller;

import com.example.entity.Book;
import com.example.exception.BookNotFoundException;
import com.example.exception.BookSaveException;
import com.example.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/book/v1")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping("/addBook")
    public ResponseEntity<?> addBook(@RequestBody Book book) {
        Book savedBook = bookService.addBook(book);
        if (savedBook == null) {
            throw new BookSaveException("Failed to save book: " + book.getTitle());
        }
        return ResponseEntity.ok(savedBook);
    }

    //http://localhost:8080/book/v1/getBook/David

    @GetMapping("/getBook/{bookName}")
    public Book getBookByName(@PathVariable("bookName") String name) {
        return bookService.getBookByName(name)
                .orElseThrow(() -> new BookNotFoundException("Book not found with name: " + name));
    }

    //http://localhost:8080/book/v1/by-author?author=David

    @GetMapping("/by-author")
    public Book getBookByAuthor(@RequestParam("author") String author) {
        return bookService.getBookByAuthor(author)
                .orElseThrow(() -> new BookNotFoundException("Book not found by author: " + author));
    }

    //http://localhost:8080/book/v1/updateBook

    @PutMapping("/updateBook")
    public ResponseEntity<Book> updateBook(@RequestBody Book book) {
        bookService.getBookById(book.getId())
                .orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + book.getId()));
        Book updatedBook = bookService.updateBook(book);
        return ResponseEntity.ok(updatedBook);
    }

    //http://localhost:8080/book/v1/deleteBook/1

    @DeleteMapping("/deleteBook/{id}")
    public ResponseEntity<String> deleteBookById(@PathVariable("id") Integer id) {
        bookService.getBookById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with ID: " + id));
        bookService.deleteBookById(id);
        return ResponseEntity.ok("Records Deleted Successfully");
    }

}
