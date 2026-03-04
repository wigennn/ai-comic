package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.EmailVerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, Long> {
    
    Optional<EmailVerificationCode> findTopByEmailAndStatusOrderByCreatedAtDesc(
            String email, EmailVerificationCode.CodeStatus status);
    
    @Query("SELECT e FROM EmailVerificationCode e WHERE e.email = :email " +
           "AND e.status = 'UNUSED' AND e.expiresAt > :now ORDER BY e.createdAt DESC")
    List<EmailVerificationCode> findValidCodesByEmail(
            @Param("email") String email, 
            @Param("now") LocalDateTime now);
    
    @Modifying
    @Query("UPDATE EmailVerificationCode e SET e.status = 'EXPIRED' " +
           "WHERE e.status = 'UNUSED' AND e.expiresAt < :now")
    int expireOldCodes(@Param("now") LocalDateTime now);
}
