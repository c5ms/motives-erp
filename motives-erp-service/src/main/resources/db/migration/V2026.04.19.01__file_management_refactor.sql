-- 文件管理重构 - 数据库迁移脚本
-- 执行顺序：先新增字段，再迁移数据，最后删除旧字段

-- Step 1: 新增category字段
ALTER TABLE sys_file ADD COLUMN category VARCHAR(50) COMMENT '业务分类';

-- Step 2: 数据迁移 - directory → category
UPDATE sys_file SET category = 'CONTRACT_PRODUCTION' WHERE directory LIKE '/contract/production%';
UPDATE sys_file SET category = 'CONTRACT_PURCHASE' WHERE directory LIKE '/contract/purchase%';
UPDATE sys_file SET category = 'CUSTOMS_EML' WHERE directory LIKE '/customs/sas/eml%';
UPDATE sys_file SET category = 'OTHER' WHERE category IS NULL;

-- Step 3: 删除旧字段
ALTER TABLE sys_file DROP COLUMN directory;
ALTER TABLE sys_file DROP COLUMN root;

-- Step 4: 添加索引（可选，用于分类统计查询优化）
CREATE INDEX idx_sys_file_category ON sys_file(category);

-- 注意事项：
-- 1. 执行前请备份数据
-- 2. 建议在低峰期执行
-- 3. 如有自定义的directory值，请先确认category映射规则