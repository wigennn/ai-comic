package com.ai.comic.interfaces.controller;

import com.ai.comic.application.service.AuthService;
import com.ai.comic.application.service.EmailVerificationService;
import com.ai.comic.interfaces.dto.LoginRequest;
import com.ai.comic.interfaces.dto.LoginResponse;
import com.ai.comic.interfaces.dto.SendCodeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "认证", description = "用户认证相关API")
@Slf4j
public class AuthController {
    
    private final EmailVerificationService emailVerificationService;
    private final AuthService authService;
    
    @PostMapping("/send-code")
    @Operation(summary = "发送邮箱验证码")
    public ResponseEntity<String> sendVerificationCode(@Valid @RequestBody SendCodeRequest request) {
        try {
            emailVerificationService.sendVerificationCode(request.getEmail());
            return ResponseEntity.ok("验证码已发送");
        } catch (Exception e) {
            log.error("发送验证码失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/login")
    @Operation(summary = "邮箱验证码登录")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            String token = authService.loginWithEmailCode(request.getEmail(), request.getCode());
            LoginResponse response = LoginResponse.builder()
                    .token(token)
                    .email(request.getEmail())
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }
}
