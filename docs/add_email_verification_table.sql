-- ============================================================================
-- 邮箱验证码表 (email_verification_codes)
-- ============================================================================
-- 用途: 存储邮箱验证码，用于登录验证
-- 说明: 验证码有效期5分钟，每个邮箱每分钟最多发送一次
-- ============================================================================
CREATE TABLE email_verification_codes (
    -- 主键：验证码唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '验证码ID，主键，自增',
    
    -- 邮箱：用户邮箱地址，必填，最大100字符
    email VARCHAR(100) NOT NULL COMMENT '用户邮箱地址',
    
    -- 验证码：6位数字验证码，必填，最大10字符
    code VARCHAR(10) NOT NULL COMMENT '验证码，6位数字',
    
    -- 状态：验证码状态
    -- unused: 未使用
    -- used: 已使用
    -- expired: 已过期
    status ENUM('unused', 'used', 'expired') DEFAULT 'unused' COMMENT '验证码状态：unused-未使用, used-已使用, expired-已过期',
    
    -- 过期时间：验证码过期时间，必填
    expires_at TIMESTAMP NOT NULL COMMENT '验证码过期时间',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 索引：优化按邮箱查询验证码
    INDEX idx_email (email),
    
    -- 索引：优化按状态查询验证码
    INDEX idx_status (status),
    
    -- 索引：优化查询未过期的验证码
    INDEX idx_email_status_expires (email, status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮箱验证码表，存储邮箱验证码信息';

-- ============================================================================
-- 说明
-- ============================================================================
-- 1. 验证码有效期：5分钟
-- 2. 验证码格式：6位数字
-- 3. 防刷机制：每个邮箱每分钟最多发送一次验证码
-- 4. 验证码使用后立即标记为已使用
-- 5. 定期清理过期验证码（建议使用定时任务）
-- ============================================================================
