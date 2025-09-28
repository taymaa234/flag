package com.ecommerce1.flag.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce1.flag.Service.BookService;
import com.ecommerce1.flag.Service.UserService;

@Controller
public class AdminController {
    @Autowired
    UserService userservice;
    @Autowired
    BookService bookservice;

    @GetMapping("/admin-dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public String showAdminDashboard() {
        // Spring Security سيتولى التحقق من الصلاحيات تلقائياً
        return "admin-dashboard";
    }

    @GetMapping("/admin/logout")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public String logout() {
        // Spring Security سيتولى إنهاء الجلسة تلقائياً
        return "redirect:/login";
    }

}
