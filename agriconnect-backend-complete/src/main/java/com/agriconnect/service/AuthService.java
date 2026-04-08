package com.agriconnect.service;

import com.agriconnect.model.User;
import com.agriconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public String register(User user) {
        Optional<User> existing = userRepository.findByEmail(user.getEmail());
        if (existing.isPresent()) {
            return "Email already registered";
        }

        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        user.setOtp(otp);
        user.setVerified(false);

        userRepository.save(user);

        System.out.println("🔥 OTP for " + user.getEmail() + " is: " + otp);

        return "User registered. OTP generated successfully.";
    }

    public String verifyOtp(String email, String otp) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        if (user.getOtp() != null && user.getOtp().equals(otp)) {
            user.setVerified(true);
            user.setOtp(null);
            userRepository.save(user);
            return "OTP verified successfully";
        }

        return "Invalid OTP";
    }

    public String login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        if (!user.isVerified()) {
            return "Please verify OTP first";
        }

        if (user.getPassword() != null && user.getPassword().equals(password)) {
            return "Login successful!";
        }

        return "Invalid credentials";
    }
}