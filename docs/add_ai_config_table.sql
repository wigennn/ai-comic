-- ============================================================================
-- AI模型配置表 (ai_model_configs)
-- ============================================================================
-- 用途: 存储用户级别的AI模型配置
-- 说明: 每个用户可以配置自己的AI模型参数，包括API密钥、模型名称等
-- ============================================================================
CREATE TABLE ai_model_configs (
    -- 主键：配置唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID，主键，自增',
    
    -- 用户ID：配置所属用户，外键关联users表
    user_id BIGINT NOT NULL COMMENT '配置所属用户ID，外键关联users表',
    
    -- 配置类型：AI服务类型
    -- text_to_image: 文生图配置
    -- image_to_animation: 图变动画配置
    -- text_to_speech: 文本转语音配置
    -- script_generation: 剧本生成配置
    config_type ENUM('text_to_image', 'image_to_animation', 'text_to_speech', 'script_generation') NOT NULL COMMENT '配置类型：text_to_image-文生图, image_to_animation-图变动画, text_to_speech-文本转语音, script_generation-剧本生成',
    
    -- 提供商：AI服务提供商
    -- openai: OpenAI
    -- leonardo: Leonardo AI
    -- custom: 自定义
    provider VARCHAR(50) NOT NULL DEFAULT 'openai' COMMENT 'AI服务提供商，如：openai、leonardo等',
    
    -- API密钥：服务API密钥，加密存储
    api_key VARCHAR(500) COMMENT 'API密钥，建议加密存储',
    
    -- 基础URL：API基础地址
    base_url VARCHAR(500) COMMENT 'API基础URL地址',
    
    -- 模型名称：使用的模型名称
    model_name VARCHAR(100) COMMENT '使用的模型名称，如：gpt-4、dall-e-3等',
    
    -- 配置参数：JSON格式存储其他配置参数
    -- 例如：{"temperature": 0.7, "size": "1024x1024", "voice": "alloy", "timeout": 60}
    config_params JSON COMMENT '其他配置参数，JSON格式存储',
    
    -- 是否启用：是否启用此配置
    enabled BOOLEAN DEFAULT TRUE COMMENT '是否启用此配置',
    
    -- 是否默认：是否为该类型的默认配置
    is_default BOOLEAN DEFAULT FALSE COMMENT '是否为该类型的默认配置',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联users表，级联删除
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- 唯一索引：同一用户同一类型只能有一个默认配置
    UNIQUE KEY uk_user_type_default (user_id, config_type, is_default),
    
    -- 索引：优化按用户查询配置
    INDEX idx_user_id (user_id),
    
    -- 索引：优化按类型查询配置
    INDEX idx_config_type (config_type),
    
    -- 索引：优化查询启用的配置
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI模型配置表，存储用户级别的AI模型配置';

-- ============================================================================
-- 配置说明
-- ============================================================================
-- 1. 每个用户可以配置多个AI服务类型的配置
-- 2. 每个类型可以配置多个提供商（但只有一个默认配置）
-- 3. API密钥建议加密存储，可以使用Spring Security的加密功能
-- 4. config_params字段存储JSON格式的配置，如：
--    - text_to_image: {"size": "1024x1024", "quality": "standard"}
--    - script_generation: {"temperature": 0.7, "max_tokens": 2000}
--    - text_to_speech: {"voice": "alloy", "language": "zh-CN"}
-- ============================================================================
