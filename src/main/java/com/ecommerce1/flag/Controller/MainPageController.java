package com.ecommerce1.flag.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce1.flag.Model.Book;
import com.ecommerce1.flag.Service.BookService;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainPageController {

    @Autowired
    private BookService bookService;

    @GetMapping("/main-page")
    public String showMainPage(Model model, HttpSession session) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);

        boolean loggedIn = session.getAttribute("userRole") != null;
        model.addAttribute("loggedIn", loggedIn);

        return "main-page";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/main-page";
    }
}
