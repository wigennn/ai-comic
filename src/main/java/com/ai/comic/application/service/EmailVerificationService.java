package com.ai.comic.application.service;

import com.ai.comic.domain.model.EmailVerificationCode;
import com.ai.comic.infrastructure.repository.EmailVerificationCodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {
    
    private final EmailVerificationCodeRepository codeRepository;
    private final JavaMailSender mailSender;
    
    private static final int CODE_LENGTH = 6;
    private static final int CODE_EXPIRY_MINUTES = 5;
    private static final int SEND_INTERVAL_SECONDS = 60; // 1分钟内只能发送一次
    
    public void sendVerificationCode(String email) {
        // 检查是否在发送间隔内
        List<EmailVerificationCode> recentCodes = codeRepository.findValidCodesByEmail(
                email, LocalDateTime.now());
        
        if (!recentCodes.isEmpty()) {
            EmailVerificationCode latestCode = recentCodes.get(0);
            long secondsSinceLastSend = java.time.Duration.between(
                    latestCode.getCreatedAt(), LocalDateTime.now()).getSeconds();
            
            if (secondsSinceLastSend < SEND_INTERVAL_SECONDS) {
                throw new RuntimeException("验证码发送过于频繁，请稍后再试");
            }
        }
        
        // 生成验证码
        String code = generateCode();
        
        // 保存验证码
        EmailVerificationCode verificationCode = EmailVerificationCode.builder()
                .email(email)
                .code(code)
                .status(EmailVerificationCode.CodeStatus.UNUSED)
                .expiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES))
                .build();
        
        codeRepository.save(verificationCode);
        
        // 发送邮件
        try {
            sendEmail(email, code);
            log.info("验证码已发送到邮箱: {}", email);
        } catch (Exception e) {
            log.error("发送验证码邮件失败: {}", e.getMessage(), e);
            throw new RuntimeException("发送验证码失败，请稍后再试");
        }
    }
    
    @Transactional
    public boolean verifyCode(String email, String code) {
        List<EmailVerificationCode> codes = codeRepository.findValidCodesByEmail(
                email, LocalDateTime.now());
        
        for (EmailVerificationCode verificationCode : codes) {
            if (verificationCode.getCode().equals(code) && verificationCode.isValid()) {
                verificationCode.markAsUsed();
                codeRepository.save(verificationCode);
                return true;
            }
        }
        
        return false;
    }
    
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
    
    private void sendEmail(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("AI漫剧平台 - 验证码");
        message.setText(String.format(
                "您的验证码是：%s\n\n验证码有效期为5分钟，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。",
                code));
        mailSender.send(message);
    }
    
    @Transactional
    public void cleanExpiredCodes() {
        codeRepository.expireOldCodes(LocalDateTime.now());
    }
}
