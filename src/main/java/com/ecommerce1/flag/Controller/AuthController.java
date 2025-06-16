package com.ecommerce1.flag.Controller;

import com.ecommerce1.flag.Service.AuthService;
import com.ecommerce1.flag.Service.AuthService.PendingUser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class AuthController {
    @Autowired
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, HttpServletRequest request,
            Model model) {
        String resultPage = authService.processLogin(email, password, request, model);
        return resultPage;
    }

    @PostMapping("/signup")
    public String signup(
            @RequestParam(required = false) String name,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String verificationCode,
            @RequestParam String redirectTo,
            Model model,
            HttpServletRequest request) {

        String ADMIN_EMAIL = "admin@books.com";

        // حالة إدخال رمز التحقق
        if (verificationCode != null && !verificationCode.isEmpty()) {
            PendingUser pending = authService.getPendingUser(email);
            if (pending == null) {
                model.addAttribute("error", "هذا البريد الإلكتروني غير موجود أو تم التحقق منه مسبقاً.");
                showSignupForm(model, email, "", true);
                return "signup";
            }

            if (pending.getVerificationCode().equals(verificationCode)) {
                authService.confirmPendingUser(email);
                request.getSession().setAttribute("userRole", "USER");
                if ("admin-dashboard".equals(redirectTo)) {
                    return "redirect:/admin-dashboard";
                } else {
                    return "redirect:/main-page";
                }
            } else {
                model.addAttribute("error", "رمز التحقق غير صحيح");
                showVerifyForm(model, email);
                return "signup";
            }
        }

        // حالة التسجيل الأولى (دون رمز تحقق)
        if (email.equalsIgnoreCase(ADMIN_EMAIL)) {
            // تسجيل أدمن مباشر
            return authService.processAdminSignup(name, email, password, redirectTo, request, model);
        } else {
            // تسجيل مستخدم عادي يبدأ التحقق
            boolean startedVerification = authService.startUserSignupVerification(name, email, password, model);
            if (!startedVerification) {
                showSignupForm(model, email, "", true);
                return "signup";
            } else {
                showVerifyForm(model, email);
                return "signup";
            }
        }
    }

    // هذي دوال مساعدة تضبط موديل العرض
    private void showSignupForm(Model model, String email, String name, boolean showSignup) {
        model.addAttribute("email", email);
        model.addAttribute("name", name);
        model.addAttribute("showSignupFields", showSignup);
        model.addAttribute("showVerifyFields", false);
        model.addAttribute("submitButtonText", "إنشاء حساب");
    }

    private void showVerifyForm(Model model, String email) {
        model.addAttribute("email", email);
        model.addAttribute("showSignupFields", false);
        model.addAttribute("showVerifyFields", true);
        model.addAttribute("submitButtonText", "تأكيد");
    }

    @PostMapping("/admin/add-reader")
    @ResponseBody // ضروري حتى يرجّع JSON بدلاً من HTML
    public ResponseEntity<?> addReaderByAdmin(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        boolean created = authService.createUserDirectly(name, email, password);

        if (created) {
            return ResponseEntity.ok().body("تم إنشاء القارئ بنجاح");
        } else {
            return ResponseEntity.badRequest().body("فشل في إنشاء القارئ (البريد موجود؟)");
        }
    }

    @GetMapping("/signup")
    public String showSignupForm() {
        return "signup";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }
}