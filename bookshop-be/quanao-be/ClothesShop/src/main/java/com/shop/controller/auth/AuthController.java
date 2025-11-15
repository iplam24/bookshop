package com.shop.controller.auth;

import com.shop.dto.auth.*;
import com.shop.dto.response.ErrorResponseDTO;
import com.shop.dto.response.MessageResponseDTO;
import com.shop.service.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // BƯỚC 1: Yêu cầu gửi OTP
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        authService.sendForgotPasswordEmail(request.getEmail());
        return ResponseEntity.ok(new MessageResponseDTO("Mã xác nhận đã được gửi đến email của bạn."));
    }

    // BƯỚC 2: Đặt lại mật khẩu (Mới)
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        authService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
        return ResponseEntity.ok(new MessageResponseDTO("Đặt lại mật khẩu thành công! Vui lòng đăng nhập."));
    }
}