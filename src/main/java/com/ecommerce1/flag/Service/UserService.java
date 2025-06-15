package com.ecommerce1.flag.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce1.flag.Model.User;
import com.ecommerce1.flag.Repo.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    @Autowired
    private JavaMailSender mailSender;
    private final Map<String, String> resetCodes = new HashMap<>();

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;

    }

    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }

    public void updateUser(Long id, String name, String email, String password) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));

        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);

        userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود بالمعرف: " + id));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public void sendResetCode(String email) {
        String code = String.valueOf((int) (Math.random() * 900000 + 100000));
        resetCodes.put(email, code);
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("رمز استعادة كلمة المرور");
        msg.setText("رمزك هو: " + code);
        mailSender.send(msg);
    }

    public boolean verifyResetCode(String email, String code) {
        return code.equals(resetCodes.get(email));
    }

    public void resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            user.setPassword(newPassword);
            userRepository.save(user);
            resetCodes.remove(email);
        }
    }

}
