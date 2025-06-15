package com.ecommerce1.flag.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce1.flag.Service.BookService;
import com.ecommerce1.flag.Service.UserService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class AdminController {
    @Autowired
    UserService userservice;
    @Autowired
    BookService bookservice;

    @GetMapping("/admin-dashboard")
    public String showAdminDashboard(HttpServletRequest request) {
        Object role = request.getSession().getAttribute("userRole");
        if (role == null || !"ADMIN".equals(role)) {
            return "redirect:/login";
        }
        return "admin-dashboard";
    }

    @GetMapping("/admin/logout")
    public String logout(HttpServletRequest request) {
        // إنهاء الجلسة الحالية
        request.getSession().invalidate();

        // إعادة التوجيه لصفحة تسجيل الدخول
        return "redirect:/login";
    }

}
