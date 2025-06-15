package com.ecommerce1.flag.Controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce1.flag.Model.Book;
import com.ecommerce1.flag.Service.BookService;

import jakarta.servlet.annotation.MultipartConfig;

@RestController
@MultipartConfig
@CrossOrigin
public class BookController {
    @Autowired
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping("/add-book")
    public String addBook(@RequestParam String book_name, @RequestPart("file") MultipartFile file,
            @RequestParam String author_name, @RequestParam String genere, @RequestParam LocalDate publish_date,
            @RequestParam int price) {
        String resultPage = bookService.processAddBook(book_name, file, author_name, genere, publish_date, price);
        return resultPage;
    }

    @DeleteMapping("/admin/book/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/admin/book/{id}")
    public ResponseEntity<String> updateBook(
            @PathVariable Long id,
            @RequestParam("book_name") String bookName,
            @RequestParam("author_name") String authorName,
            @RequestParam("genere") String genre,
            @RequestParam("publish_date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate publishDate,
            @RequestParam("price") int price,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            bookService.updateBook(id, bookName, authorName, genre, publishDate, price, file);
            return ResponseEntity.ok("تم تعديل الكتاب");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("فشل التعديل: " + e.getMessage());
        }
    }

    @GetMapping("/admin/book/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return ResponseEntity.ok(book);
    }

}
