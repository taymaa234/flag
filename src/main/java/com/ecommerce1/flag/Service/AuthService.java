package com.ecommerce1.flag.Service;

import com.ecommerce1.flag.Model.User;
import com.ecommerce1.flag.Repo.UserRepository;

import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private JavaMailSender mailSender;

    private final String ADMIN_EMAIL = "admin@books.com";
    private final String ADMIN_PASSWORD = "admin123";

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String processLogin(String email, String password, HttpServletRequest request, Model model) {

        if (email.equals(ADMIN_EMAIL) && password.equals(ADMIN_PASSWORD)) {
            request.getSession().setAttribute("userRole", "ADMIN");
            return "redirect:/admin-dashboard";
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null && user.getPassword().equals(password)) {
            request.getSession().setAttribute("userRole", "USER");
            return "redirect:/main-page";
        }

        model.addAttribute("error", "البريد الإلكتروني أو كلمة المرور غير صحيحة");
        return "login";
    }

    private ConcurrentHashMap<String, PendingUser> pendingUsers = new ConcurrentHashMap<>();

    public static class PendingUser {
        private String name, email, password, verificationCode;

        public PendingUser(String name, String email, String password, String verificationCode) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.verificationCode = verificationCode;
        }

        public String getVerificationCode() {
            return verificationCode;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPassword() {
            return password;
        }
    }

    // تسجيل أدمن مباشر (بدون تأكيد)
    public String processAdminSignup(String name, String email, String password, String redirectTo,
            HttpServletRequest request, Model model) {
        // تحقق مبسط من الصحة والإيميل مستخدم وغيرها حسب حاجتك
        if (userRepository.findByEmail(email).isPresent()) {
            model.addAttribute("error", "البريد الإلكتروني مستخدم بالفعل");
            return "signup";
        }
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(password);
        userRepository.save(newUser);

        request.getSession().setAttribute("userRole", "ADMIN");

        if ("admin-dashboard".equals(redirectTo)) {
            return "redirect:/admin-dashboard";
        } else {
            return "redirect:/main-page";
        }
    }

    // بدء عملية تأكيد اليوزر (توليد كود + إرسال + حفظ مؤقت)
    public boolean startUserSignupVerification(String name, String email, String password, Model model) {
        if (userRepository.findByEmail(email).isPresent() || pendingUsers.containsKey(email)) {
            model.addAttribute("error", "البريد الإلكتروني مستخدم بالفعل");
            return false;
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        if (!email.matches(emailRegex)) {
            model.addAttribute("error", "تنسيق البريد الإلكتروني غير صحيح");
            return false;
        }

        String code = String.format("%06d", new Random().nextInt(999999));

        PendingUser pendingUser = new PendingUser(name, email, password, code);
        pendingUsers.put(email, pendingUser);

        sendVerificationEmail(email, code);

        model.addAttribute("info", "تم إرسال رمز التحقق إلى بريدك الإلكتروني");
        return true;
    }

    // جلب المستخدم المؤقت (في حالة التحقق)
    public PendingUser getPendingUser(String email) {
        return pendingUsers.get(email);
    }

    // تأكيد المستخدم وحفظه نهائياً وحذف مؤقت
    public void confirmPendingUser(String email) {
        PendingUser pending = pendingUsers.get(email);
        if (pending != null) {
            User newUser = new User();
            newUser.setName(pending.getName());
            newUser.setEmail(pending.getEmail());
            newUser.setPassword(pending.getPassword());
            userRepository.save(newUser);
            pendingUsers.remove(email);
        }
    }

    private void sendVerificationEmail(String email, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("رمز التحقق من التسجيل");
            message.setText("رمز التحقق الخاص بك هو: " + code);
            // message.setFrom("your_email@gmail.com");

            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("فشل إرسال البريد: " + e.getMessage());
        }
    }

    public boolean createUserDirectly(String name, String email, String password) {
        if (userRepository.existsByEmail(email))
            return false;

        User reader = new User();
        reader.setName(name);
        reader.setEmail(email);
        reader.setPassword(password);

        userRepository.save(reader);
        return true;
    }

}
