package com.ai.comic.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_verification_codes", 
       indexes = {
           @Index(name = "idx_email", columnList = "email"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_email_status_expires", columnList = "email,status,expires_at")
       })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationCode {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String email;
    
    @Column(nullable = false, length = 10)
    private String code;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CodeStatus status = CodeStatus.UNUSED;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isValid() {
        return status == CodeStatus.UNUSED && !isExpired();
    }
    
    public void markAsUsed() {
        this.status = CodeStatus.USED;
    }
    
    public enum CodeStatus {
        UNUSED, USED, EXPIRED
    }
}
