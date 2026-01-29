package com.example.employee.controller;

import com.example.employee.dto.ApiResponse;
import com.example.employee.repository.UserRepository;
import com.example.employee.service.EmailService;
import com.example.employee.util.JwtUtil;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/token")
public class EmailController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;

    @GetMapping("/verify")
    public ResponseEntity<ApiResponse> verifyUser(@RequestParam("token") String token) {
        String username = jwtUtil.extractUsername(token);

        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setVerified(true);
                    userRepository.save(user);

                    try {
                        emailService.sendConfirmationEmail(user);
                    } catch (MessagingException e) {
                        return ResponseEntity.status(500)
                                .body(new ApiResponse("error", "Verification succeeded but email failed to send."));
                    }

                    return ResponseEntity.ok(new ApiResponse("success", "User verified successfully! Confirmation email sent."));
                })
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new ApiResponse("error", "User not found")));
    }




}
