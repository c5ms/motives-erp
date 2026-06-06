-- SysFile 添加文件类型和显示名称字段
-- 业务背景：支持列表级文件管理时区分文件类型，用户可自定义文件显示名

-- 添加文件类型字段（列表级文件管理时使用，如报关单、发票等）
ALTER TABLE sys_file ADD COLUMN file_type VARCHAR(50) COMMENT '文件类型（列表级文件管理时使用）';

-- 添加显示名称字段（用户自定义，便于识别）
ALTER TABLE sys_file ADD COLUMN display_name VARCHAR(500) COMMENT '显示名称（用户自定义）';