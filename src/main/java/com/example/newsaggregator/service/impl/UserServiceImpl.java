package com.example.newsaggregator.service.impl;

import com.example.newsaggregator.dto.RegisterDto;
import com.example.newsaggregator.model.Role;
import com.example.newsaggregator.model.User;
import com.example.newsaggregator.repository.RoleRepository;
import com.example.newsaggregator.repository.UserRepository;
import com.example.newsaggregator.service.EmailService;
import com.example.newsaggregator.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    public void registerUser(RegisterDto registerDto) {
        if (userRepository.existsByUsername(registerDto.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        if (userRepository.existsByEmail(registerDto.getEmail())) {
            throw new RuntimeException("Email is already taken!");
        }
        User user = new User();
        user.setUsername(registerDto.getUsername());
        user.setEmail(registerDto.getEmail());
        user.setPassword(passwordEncoder.encode(registerDto.getPassword()));
        Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> {
            Role newUserRole = new Role();
            newUserRole.setName("ROLE_USER");
            return roleRepository.save(newUserRole);
        });
        user.setRoles(Set.of(userRole));
        user.setVerificationToken(UUID.randomUUID().toString());
        userRepository.save(user);
        String verificationLink = "http://localhost:8080/auth/verify?token=" + user.getVerificationToken();
        String emailBody = "Click the link to verify your account: " + verificationLink;
        emailService.sendEmail(user.getEmail(), "Account Verification", emailBody);
    }

    @Override
    public boolean verifyUser(String token) {
        User user = userRepository.findByVerificationToken(token).orElse(null);
        if (user == null) {
            return false;
        }
        user.setEnabled(true);
        user.setVerificationToken(null);
        userRepository.save(user);
        return true;
    }

    // We will implement these later if needed
    @Override
    public void createPasswordResetTokenForUser(String email) {}
    @Override
    public boolean resetPassword(String token, String newPassword) { return false; }
}