package com.ai.comic.application.service;

import com.ai.comic.domain.model.User;
import com.ai.comic.infrastructure.repository.UserRepository;
import com.ai.comic.infrastructure.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final UserRepository userRepository;
    private final EmailVerificationService emailVerificationService;
    private final JwtUtil jwtUtil;
    
    @Transactional
    public String loginWithEmailCode(String email, String code) {
        // 验证验证码
        boolean isValid = emailVerificationService.verifyCode(email, code);
        if (!isValid) {
            throw new RuntimeException("验证码错误或已过期");
        }
        
        // 查找或创建用户
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    // 如果用户不存在，自动创建
                    String username = generateUsernameFromEmail(email);
                    User newUser = User.builder()
                            .email(email)
                            .username(username)
                            .passwordHash("") // 邮箱登录不需要密码
                            .build();
                    return userRepository.save(newUser);
                });
        
        // 生成JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        log.info("用户登录成功: email={}, userId={}", email, user.getId());
        
        return token;
    }
    
    public Long getUserIdFromToken(String token) {
        try {
            return jwtUtil.extractUserId(token);
        } catch (Exception e) {
            throw new RuntimeException("无效的token");
        }
    }
    
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }
    
    private String generateUsernameFromEmail(String email) {
        String baseUsername = email.split("@")[0];
        String username = baseUsername;
        int suffix = 1;
        
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + suffix;
            suffix++;
        }
        
        return username;
    }
}
