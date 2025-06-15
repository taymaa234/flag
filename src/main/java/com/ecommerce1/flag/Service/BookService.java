package com.ecommerce1.flag.Service;

import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce1.flag.Model.Book;
import com.ecommerce1.flag.Repo.BookRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class BookService {
    @Autowired
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public String processAddBook(String book_name, MultipartFile file, String author_name, String genere,
            LocalDate publish_date, int price) {
        try {
            String uploadDir = "uploads/";
            Files.createDirectories(Paths.get(uploadDir));

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String imageUrl = "http://localhost:8080/" + uploadDir + fileName;

            Book newBook = new Book();
            newBook.setBook_name(book_name);
            newBook.setCover_pic(imageUrl);
            newBook.setAuthor_name(author_name);
            newBook.setGenere(genere);
            newBook.setPublish_date(publish_date);
            newBook.setPrice(price);

            bookRepository.save(newBook);
            return "admin-dashboard";
        } catch (IOException e) {
            e.printStackTrace();
            return "error"; // صفحة خطأ أو رسالة مناسبة
        }
    }

    public List<Book> getAllBooks() {

        return bookRepository.findAll();
    }

    public void deleteBookById(Long id) {
        bookRepository.deleteById(id);
    }

    public void updateBook(Long id, String bookName, String authorName, String genre, LocalDate publishDate, int price,
            MultipartFile file) throws IOException {
        Book book = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("الكتاب غير موجود"));

        book.setBook_name(bookName);
        book.setAuthor_name(authorName);
        book.setGenere(genre);
        book.setPublish_date(publishDate);
        book.setPrice(price);

        if (file != null && !file.isEmpty()) {
            String uploadDir = "uploads/";
            Files.createDirectories(Paths.get(uploadDir));

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String imageUrl = "http://localhost:8080/" + uploadDir + fileName;
            book.setCover_pic(imageUrl);
        }

        bookRepository.save(book);
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("الكتاب غير موجود بالمعرف: " + id));
    }

}