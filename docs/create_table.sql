-- ============================================================================
-- AI漫剧平台数据库设计
-- ============================================================================
-- 数据库名称: ai_comic
-- 字符集: utf8mb4 (支持emoji和特殊字符)
-- 存储引擎: InnoDB (支持事务和外键)
-- ============================================================================

-- ============================================================================
-- 用户表 (users)
-- ============================================================================
-- 用途: 存储平台用户的基本信息
-- 说明: 用户注册、登录、个人信息管理
-- ============================================================================
CREATE TABLE users (
    -- 主键：用户唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID，主键，自增',
    
    -- 用户名：登录用户名，唯一，最大50字符
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名，唯一，用于登录',
    
    -- 邮箱：用户邮箱地址，唯一，最大100字符
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '邮箱地址，唯一，用于登录和找回密码',
    
    -- 密码哈希：加密后的密码，使用BCrypt等算法，最大255字符
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希值，使用BCrypt加密',
    
    -- 头像URL：用户头像图片地址，可选，最大500字符
    avatar_url VARCHAR(500) COMMENT '用户头像URL地址',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 索引：优化用户名查询
    INDEX idx_username (username),
    
    -- 索引：优化邮箱查询
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表，存储用户基本信息';

-- ============================================================================
-- 项目表 (projects)
-- ============================================================================
-- 用途: 存储用户创建的漫剧项目
-- 说明: 每个项目代表一个完整的漫剧作品，包含多个场景
-- ============================================================================
CREATE TABLE projects (
    -- 主键：项目唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '项目ID，主键，自增',
    
    -- 用户ID：项目所属用户，外键关联users表
    user_id BIGINT NOT NULL COMMENT '项目所属用户ID，外键关联users表',
    
    -- 项目标题：项目名称，必填，最大200字符
    title VARCHAR(200) NOT NULL COMMENT '项目标题，必填',
    
    -- 项目描述：项目详细描述，可选，文本类型
    description TEXT COMMENT '项目描述，可选',
    
    -- 封面图片URL：项目封面图片地址，可选，最大500字符
    cover_image_url VARCHAR(500) COMMENT '项目封面图片URL',
    
    -- 项目状态：项目当前状态
    -- draft: 草稿状态，可编辑
    -- processing: 处理中，正在生成视频
    -- completed: 已完成，视频生成成功
    -- failed: 失败，生成过程中出错
    status ENUM('draft', 'processing', 'completed', 'failed') DEFAULT 'draft' COMMENT '项目状态：draft-草稿, processing-处理中, completed-已完成, failed-失败',
    
    -- 视频URL：最终生成的视频文件地址，可选，最大500字符
    video_url VARCHAR(500) COMMENT '最终生成的视频URL地址',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联users表，级联删除（删除用户时删除其所有项目）
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- 索引：优化按用户查询项目
    INDEX idx_user_id (user_id),
    
    -- 索引：优化按状态查询项目
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表，存储漫剧项目信息';

-- ============================================================================
-- 剧本表 (scripts)
-- ============================================================================
-- 用途: 存储项目中每个场景的剧本内容
-- 说明: 一个项目包含多个场景，每个场景对应一个剧本记录
-- ============================================================================
CREATE TABLE scripts (
    -- 主键：剧本唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '剧本ID，主键，自增',
    
    -- 项目ID：所属项目，外键关联projects表
    project_id BIGINT NOT NULL COMMENT '所属项目ID，外键关联projects表',
    
    -- 场景编号：场景在项目中的顺序编号，从1开始递增
    scene_number INT NOT NULL COMMENT '场景编号，从1开始递增',
    
    -- 文本内容：场景的文本内容，必填，文本类型
    text_content TEXT NOT NULL COMMENT '场景文本内容，必填',
    
    -- 角色名称：场景中出现的角色名称，可选，最大100字符
    character_name VARCHAR(100) COMMENT '角色名称，可选',
    
    -- 情绪：场景的情绪描述（如：开心、悲伤、紧张等），可选，最大50字符
    emotion VARCHAR(50) COMMENT '情绪描述，如：开心、悲伤、紧张等',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联projects表，级联删除（删除项目时删除其所有剧本）
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    
    -- 索引：优化按项目查询剧本
    INDEX idx_project_id (project_id),
    
    -- 索引：优化按场景编号排序
    INDEX idx_scene_number (scene_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='剧本表，存储项目中的场景剧本内容';

-- ============================================================================
-- 图片表 (images)
-- ============================================================================
-- 用途: 存储文生图（Text-to-Image）生成的图片信息
-- 说明: 每个场景可以生成一张或多张图片，用于后续制作动画
-- ============================================================================
CREATE TABLE images (
    -- 主键：图片唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片ID，主键，自增',
    
    -- 项目ID：所属项目，外键关联projects表
    project_id BIGINT NOT NULL COMMENT '所属项目ID，外键关联projects表',
    
    -- 剧本ID：关联的剧本，外键关联scripts表，可选
    script_id BIGINT COMMENT '关联的剧本ID，外键关联scripts表，可选',
    
    -- 场景编号：对应的场景编号，用于关联场景
    scene_number INT NOT NULL COMMENT '对应的场景编号',
    
    -- 提示词：用于生成图片的AI提示词，必填，文本类型
    prompt TEXT NOT NULL COMMENT '图片生成提示词，用于AI生成图片',
    
    -- 图片URL：生成的图片文件地址，必填，最大500字符
    image_url VARCHAR(500) NOT NULL COMMENT '图片URL地址',
    
    -- 图片宽度：图片像素宽度，可选
    width INT COMMENT '图片宽度（像素）',
    
    -- 图片高度：图片像素高度，可选
    height INT COMMENT '图片高度（像素）',
    
    -- 模型名称：使用的AI模型名称（如：dall-e-3），可选，最大100字符
    model_name VARCHAR(100) COMMENT '使用的AI模型名称，如：dall-e-3',
    
    -- 处理状态：图片生成状态
    -- pending: 等待处理
    -- processing: 处理中
    -- completed: 已完成
    -- failed: 失败
    status ENUM('pending', 'processing', 'completed', 'failed') DEFAULT 'pending' COMMENT '处理状态：pending-等待, processing-处理中, completed-已完成, failed-失败',
    
    -- 错误信息：如果生成失败，记录错误信息，可选，文本类型
    error_message TEXT COMMENT '错误信息，生成失败时记录',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联projects表，级联删除
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    
    -- 外键：关联scripts表，删除剧本时设置为NULL
    FOREIGN KEY (script_id) REFERENCES scripts(id) ON DELETE SET NULL,
    
    -- 索引：优化按项目查询图片
    INDEX idx_project_id (project_id),
    
    -- 索引：优化按状态查询图片
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图片表，存储文生图生成的图片信息';

-- ============================================================================
-- 动画表 (animations)
-- ============================================================================
-- 用途: 存储图变动画（Image-to-Animation）生成的动画信息
-- 说明: 将静态图片转换为动画片段，用于视频合成
-- ============================================================================
CREATE TABLE animations (
    -- 主键：动画唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '动画ID，主键，自增',
    
    -- 项目ID：所属项目，外键关联projects表
    project_id BIGINT NOT NULL COMMENT '所属项目ID，外键关联projects表',
    
    -- 图片ID：源图片，外键关联images表
    image_id BIGINT NOT NULL COMMENT '源图片ID，外键关联images表',
    
    -- 动画URL：生成的动画文件地址，可选，最大500字符
    animation_url VARCHAR(500) COMMENT '动画文件URL地址',
    
    -- 时长：动画时长（秒），可选，精确到小数点后2位
    duration_seconds DECIMAL(10,2) COMMENT '动画时长（秒），精确到小数点后2位',
    
    -- 帧率：动画帧率，默认24fps
    fps INT DEFAULT 24 COMMENT '动画帧率，默认24fps',
    
    -- 模型名称：使用的AI模型名称（如：leonardo），可选，最大100字符
    model_name VARCHAR(100) COMMENT '使用的AI模型名称，如：leonardo',
    
    -- 处理状态：动画生成状态
    -- pending: 等待处理
    -- processing: 处理中
    -- completed: 已完成
    -- failed: 失败
    status ENUM('pending', 'processing', 'completed', 'failed') DEFAULT 'pending' COMMENT '处理状态：pending-等待, processing-处理中, completed-已完成, failed-失败',
    
    -- 错误信息：如果生成失败，记录错误信息，可选，文本类型
    error_message TEXT COMMENT '错误信息，生成失败时记录',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联projects表，级联删除
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    
    -- 外键：关联images表，级联删除（删除图片时删除其动画）
    FOREIGN KEY (image_id) REFERENCES images(id) ON DELETE CASCADE,
    
    -- 索引：优化按项目查询动画
    INDEX idx_project_id (project_id),
    
    -- 索引：优化按图片查询动画
    INDEX idx_image_id (image_id),
    
    -- 索引：优化按状态查询动画
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动画表，存储图变动画生成的动画信息';

-- ============================================================================
-- 配音表 (voice_overs)
-- ============================================================================
-- 用途: 存储文本转语音（Text-to-Speech）生成的音频信息
-- 说明: 为每个场景的剧本生成对应的语音配音
-- ============================================================================
CREATE TABLE voice_overs (
    -- 主键：配音唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配音ID，主键，自增',
    
    -- 项目ID：所属项目，外键关联projects表
    project_id BIGINT NOT NULL COMMENT '所属项目ID，外键关联projects表',
    
    -- 剧本ID：关联的剧本，外键关联scripts表
    script_id BIGINT NOT NULL COMMENT '关联的剧本ID，外键关联scripts表',
    
    -- 音频URL：生成的音频文件地址，可选，最大500字符
    audio_url VARCHAR(500) COMMENT '音频文件URL地址',
    
    -- 文本内容：用于生成语音的文本内容，必填，文本类型
    text_content TEXT NOT NULL COMMENT '用于生成语音的文本内容',
    
    -- 音色类型：使用的音色类型（如：alloy、echo等），可选，最大50字符
    voice_type VARCHAR(50) COMMENT '音色类型，如：alloy、echo等',
    
    -- 语言：音频语言代码，默认zh-CN（中文），最大20字符
    language VARCHAR(20) DEFAULT 'zh-CN' COMMENT '音频语言代码，默认zh-CN',
    
    -- 时长：音频时长（秒），可选，精确到小数点后2位
    duration_seconds DECIMAL(10,2) COMMENT '音频时长（秒），精确到小数点后2位',
    
    -- 模型名称：使用的AI模型名称（如：tts-1），可选，最大100字符
    model_name VARCHAR(100) COMMENT '使用的AI模型名称，如：tts-1',
    
    -- 处理状态：配音生成状态
    -- pending: 等待处理
    -- processing: 处理中
    -- completed: 已完成
    -- failed: 失败
    status ENUM('pending', 'processing', 'completed', 'failed') DEFAULT 'pending' COMMENT '处理状态：pending-等待, processing-处理中, completed-已完成, failed-失败',
    
    -- 错误信息：如果生成失败，记录错误信息，可选，文本类型
    error_message TEXT COMMENT '错误信息，生成失败时记录',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联projects表，级联删除
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    
    -- 外键：关联scripts表，级联删除（删除剧本时删除其配音）
    FOREIGN KEY (script_id) REFERENCES scripts(id) ON DELETE CASCADE,
    
    -- 索引：优化按项目查询配音
    INDEX idx_project_id (project_id),
    
    -- 索引：优化按剧本查询配音
    INDEX idx_script_id (script_id),
    
    -- 索引：优化按状态查询配音
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配音表，存储文本转语音生成的音频信息';

-- ============================================================================
-- 视频表 (videos)
-- ============================================================================
-- 用途: 存储最终合成的视频信息
-- 说明: 将动画片段和配音合成为完整的视频文件
-- ============================================================================
CREATE TABLE videos (
    -- 主键：视频唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '视频ID，主键，自增',
    
    -- 项目ID：所属项目，外键关联projects表
    project_id BIGINT NOT NULL COMMENT '所属项目ID，外键关联projects表',
    
    -- 视频URL：最终生成的视频文件地址，必填，最大500字符
    video_url VARCHAR(500) NOT NULL COMMENT '视频文件URL地址',
    
    -- 缩略图URL：视频缩略图地址，可选，最大500字符
    thumbnail_url VARCHAR(500) COMMENT '视频缩略图URL地址',
    
    -- 时长：视频时长（秒），可选，精确到小数点后2位
    duration_seconds DECIMAL(10,2) COMMENT '视频时长（秒），精确到小数点后2位',
    
    -- 宽度：视频宽度（像素），可选
    width INT COMMENT '视频宽度（像素）',
    
    -- 高度：视频高度（像素），可选
    height INT COMMENT '视频高度（像素）',
    
    -- 文件大小：视频文件大小（字节），可选
    file_size BIGINT COMMENT '视频文件大小（字节）',
    
    -- 格式：视频格式，默认mp4，最大20字符
    format VARCHAR(20) DEFAULT 'mp4' COMMENT '视频格式，默认mp4',
    
    -- 处理状态：视频合成状态
    -- pending: 等待处理
    -- processing: 处理中
    -- completed: 已完成
    -- failed: 失败
    status ENUM('pending', 'processing', 'completed', 'failed') DEFAULT 'pending' COMMENT '处理状态：pending-等待, processing-处理中, completed-已完成, failed-失败',
    
    -- 错误信息：如果合成失败，记录错误信息，可选，文本类型
    error_message TEXT COMMENT '错误信息，合成失败时记录',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 外键：关联projects表，级联删除
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    
    -- 索引：优化按项目查询视频
    INDEX idx_project_id (project_id),
    
    -- 索引：优化按状态查询视频
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频表，存储最终合成的视频信息';

-- ============================================================================
-- 任务队列表 (tasks)
-- ============================================================================
-- 用途: 存储异步任务的执行状态和结果
-- 说明: 用于跟踪AI生成任务的进度，支持任务队列和重试机制
-- ============================================================================
CREATE TABLE tasks (
    -- 主键：任务唯一标识，自增
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID，主键，自增',
    
    -- 项目ID：所属项目，外键关联projects表
    project_id BIGINT NOT NULL COMMENT '所属项目ID，外键关联projects表',
    
    -- 任务类型：任务类型枚举
    -- text_to_image: 文生图任务
    -- image_to_animation: 图变动画任务
    -- text_to_speech: 文本转语音任务
    -- video_compose: 视频合成任务
    task_type ENUM('text_to_image', 'image_to_animation', 'text_to_speech', 'video_compose') NOT NULL COMMENT '任务类型：text_to_image-文生图, image_to_animation-图变动画, text_to_speech-文本转语音, video_compose-视频合成',
    
    -- 任务数据：任务输入参数，JSON格式存储
    task_data JSON COMMENT '任务输入参数，JSON格式',
    
    -- 任务状态：任务执行状态
    -- pending: 等待执行
    -- processing: 执行中
    -- completed: 已完成
    -- failed: 失败
    status ENUM('pending', 'processing', 'completed', 'failed') DEFAULT 'pending' COMMENT '任务状态：pending-等待, processing-执行中, completed-已完成, failed-失败',
    
    -- 进度：任务执行进度（0-100），默认0
    progress INT DEFAULT 0 COMMENT '任务执行进度（0-100）',
    
    -- 结果数据：任务执行结果，JSON格式存储
    result_data JSON COMMENT '任务执行结果，JSON格式',
    
    -- 错误信息：如果任务失败，记录错误信息，可选，文本类型
    error_message TEXT COMMENT '错误信息，任务失败时记录',
    
    -- 创建时间：记录创建时间，自动设置
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间：记录最后更新时间，自动更新
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    
    -- 完成时间：任务完成时间，可选
    completed_at TIMESTAMP NULL COMMENT '任务完成时间',
    
    -- 外键：关联projects表，级联删除
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    
    -- 索引：优化按项目查询任务
    INDEX idx_project_id (project_id),
    
    -- 索引：优化按状态查询任务
    INDEX idx_status (status),
    
    -- 索引：优化按任务类型查询
    INDEX idx_task_type (task_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务队列表，存储异步任务的执行状态和结果';

-- ============================================================================
-- 数据库设计说明
-- ============================================================================
-- 1. 表关系说明：
--    - users (1) -> (N) projects: 一个用户可以有多个项目
--    - projects (1) -> (N) scripts: 一个项目可以有多个剧本场景
--    - projects (1) -> (N) images: 一个项目可以生成多张图片
--    - projects (1) -> (N) animations: 一个项目可以生成多个动画
--    - projects (1) -> (N) voice_overs: 一个项目可以有多个配音
--    - projects (1) -> (N) videos: 一个项目可以生成多个视频（历史版本）
--    - projects (1) -> (N) tasks: 一个项目可以有多个任务
--    - scripts (1) -> (N) images: 一个剧本可以生成多张图片
--    - scripts (1) -> (N) voice_overs: 一个剧本可以生成多个配音
--    - images (1) -> (N) animations: 一张图片可以生成多个动画
--
-- 2. 索引设计：
--    - 所有外键字段都建立了索引，优化关联查询
--    - 状态字段建立了索引，优化状态筛选
--    - 用户名和邮箱建立了唯一索引，保证唯一性
--
-- 3. 级联删除策略：
--    - 删除用户时，级联删除其所有项目及相关数据
--    - 删除项目时，级联删除其所有剧本、图片、动画、配音、视频、任务
--    - 删除剧本时，级联删除其配音，图片的script_id设置为NULL
--    - 删除图片时，级联删除其动画
--
-- 4. 字符集说明：
--    - 使用utf8mb4字符集，支持emoji和特殊字符
--    - 使用InnoDB存储引擎，支持事务和外键约束
--
-- 5. 时间字段说明：
--    - created_at: 记录创建时间，仅在插入时设置
--    - updated_at: 记录更新时间，插入和更新时自动更新
--    - completed_at: 记录完成时间，仅在任务完成时设置
-- ============================================================================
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
