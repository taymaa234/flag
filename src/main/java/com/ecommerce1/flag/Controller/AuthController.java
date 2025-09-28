package com.ecommerce1.flag.Controller;

import com.ecommerce1.flag.Service.AuthService;
import com.ecommerce1.flag.Service.AuthService.PendingUser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

@Controller
public class AuthController {

    @Autowired
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/signup")
    public String showSignupForm() { return "signup"; }

    @GetMapping("/login")
    public String showLoginForm() { return "login"; }

    @PostMapping("/signup")
    public String signup(
            @RequestParam(required = false) String name,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String verificationCode,
            @RequestParam String redirectTo,
            Model model,
            HttpServletRequest request) {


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
                if ("admin-dashboard".equals(redirectTo)) return "redirect:/admin-dashboard";
                return "redirect:/main-page";
            } else {
                model.addAttribute("error", "رمز التحقق غير صحيح");
                showVerifyForm(model, email);
                return "signup";
            }
        }

        

        // تسجيل مستخدم عادي يبدأ التحقق
        boolean started = authService.startUserSignupVerification(name, email, password, model);
        if (!started) {
            showSignupForm(model, email, "", true);
            return "signup";
        } else {
            showVerifyForm(model, email);
            return "signup";
        }
    }

    // --- دوال مساعدة ---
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
    @ResponseBody
    public ResponseEntity<?> addReaderByAdmin(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        boolean created = authService.createUserDirectly(name, email, password);
        if (created) return ResponseEntity.ok().body("تم إنشاء القارئ بنجاح");
        return ResponseEntity.badRequest().body("فشل في إنشاء القارئ (البريد موجود؟)");
    }
}
