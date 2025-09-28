package com.ecommerce1.flag.Service;

import com.ecommerce1.flag.Model.User;
import com.ecommerce1.flag.Repo.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private PasswordEncoder passwordEncoder;



    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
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

        public String getVerificationCode() { return verificationCode; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
    }

    // --- تسجيل أدمن مباشر ---
    public String processAdminSignup(String name, String email, String password, String redirectTo,
                                     HttpServletRequest request, Model model) {

        if (userRepository.findByEmail(email).isPresent()) {
            model.addAttribute("error", "البريد الإلكتروني مستخدم بالفعل");
            return "signup";
        }

        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(User.UserRole.ADMIN);
        userRepository.save(newUser);

        // تسجيل Authentication مباشرة
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        newUser.getEmail(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );
        SecurityContextHolder.getContext().setAuthentication(authToken);

        if ("admin-dashboard".equals(redirectTo)) return "redirect:/admin-dashboard";
        return "redirect:/main-page";
    }

    // --- تسجيل مستخدم عادي مع رمز تحقق ---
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

    public PendingUser getPendingUser(String email) {
        return pendingUsers.get(email);
    }

    public void confirmPendingUser(String email) {
        PendingUser pending = pendingUsers.get(email);
        if (pending != null) {
            User newUser = new User();
            newUser.setName(pending.getName());
            newUser.setEmail(pending.getEmail());
            newUser.setPassword(passwordEncoder.encode(pending.getPassword()));
            newUser.setRole(User.UserRole.USER);
            userRepository.save(newUser);

            // تسجيل Authentication مباشرة
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            newUser.getEmail(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_USER"))
                    );
            SecurityContextHolder.getContext().setAuthentication(authToken);

            pendingUsers.remove(email);
        }
    }

    private void sendVerificationEmail(String email, String code) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("رمز التحقق من التسجيل");
            message.setText("رمز التحقق الخاص بك هو: " + code);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("فشل إرسال البريد: " + e.getMessage());
        }
    }

    // --- إنشاء مستخدم مباشرة بواسطة الأدمن ---
    public boolean createUserDirectly(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) return false;

        User reader = new User();
        reader.setName(name);
        reader.setEmail(email);
        reader.setPassword(passwordEncoder.encode(password));
        reader.setRole(User.UserRole.USER);
        userRepository.save(reader);
        return true;
    }
    public boolean isRoleCredentials(String email, String rawPassword, User.UserRole role) {
        return userRepository.findByEmailAndRole(email, role)
                .map(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
                .orElse(false);
    }
    
}
