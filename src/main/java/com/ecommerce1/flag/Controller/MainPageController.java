package com.ecommerce1.flag.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce1.flag.Model.Book;
import com.ecommerce1.flag.Service.BookService;

@Controller
public class MainPageController {

    @Autowired
    private BookService bookService;

    @GetMapping("/main-page")
    public String showMainPage(Model model) {
        List<Book> books = bookService.getAllBooks();
        model.addAttribute("books", books);

        // استخدام Spring Security للتحقق من حالة تسجيل الدخول
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean loggedIn = authentication != null && authentication.isAuthenticated() && 
                          !"anonymousUser".equals(authentication.getName());
        model.addAttribute("loggedIn", loggedIn);

        return "main-page";
    }

    // تم إزالة logout endpoint لأن Spring Security يتولى ذلك تلقائياً
}
