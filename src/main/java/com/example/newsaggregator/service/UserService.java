package com.example.newsaggregator.service;

import com.example.newsaggregator.dto.RegisterDto;

public interface UserService {
    void registerUser(RegisterDto registerDto);
    boolean verifyUser(String token);
    void createPasswordResetTokenForUser(String email);
    boolean resetPassword(String token, String newPassword);
}