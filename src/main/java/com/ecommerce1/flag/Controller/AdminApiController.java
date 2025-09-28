package com.ecommerce1.flag.Controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.ecommerce1.flag.Model.Book;
import com.ecommerce1.flag.Model.User;
import com.ecommerce1.flag.Service.BookService;
import com.ecommerce1.flag.Service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@CrossOrigin(origins = "*")
@RestController
public class AdminApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private BookService bookService;

    @GetMapping(value = "/admin/books-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public SseEmitter streamBooks() {
        SseEmitter emitter = new SseEmitter();

        new Thread(() -> {
            try {
                List<Book> books = bookService.getAllBooks();

                ObjectMapper mapper = new ObjectMapper();
                mapper.registerModule(new JavaTimeModule()); // مهم جداً للتعامل مع LocalDate

                for (Book book : books) {
                    String bookJson = mapper.writeValueAsString(book);
                    emitter.send(SseEmitter.event()
                            .name("message")
                            .data(bookJson)
                            .id(String.valueOf(book.getId())));
                }

                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }

    @GetMapping(value = "/admin/users-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public SseEmitter streamUsers() {
        SseEmitter emitter = new SseEmitter();

        new Thread(() -> {
            try {
                List<User> users = userService.getAllUsers();
                ObjectMapper mapper = new ObjectMapper(); // JSON mapper

                for (User user : users) {
                    String userJson = mapper.writeValueAsString(user);
                    emitter.send(SseEmitter.event()
                            .name("message")
                            .data(userJson)
                            .id(String.valueOf(user.getId())));
                }
                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;

    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/admin/books")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }
}
