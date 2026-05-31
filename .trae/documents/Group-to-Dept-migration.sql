-- ============================================
-- Group → Dept 数据库迁移脚本
-- 业务定位：部门
-- 执行前请备份数据库
-- ============================================

-- 1. 重命名表 sys_group → sys_dept
ALTER TABLE sys_group RENAME TO sys_dept;

-- 2. 重命名表 sys_user_group → sys_user_dept
ALTER TABLE sys_user_group RENAME TO sys_user_dept;

-- 3. 重命名列 sys_user_dept.group_id → dept_id
ALTER TABLE sys_user_dept CHANGE group_id dept_id BIGINT NOT NULL;

-- 4. 更新外键约束名称（如需要）
-- 注意：外键约束名称可能因数据库版本不同而不同
-- 请先查询现有外键约束名称：
-- SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE 
-- WHERE TABLE_NAME = 'sys_user_dept' AND COLUMN_NAME = 'dept_id';

-- 如果存在外键约束，需要先删除再重建：
-- ALTER TABLE sys_user_dept DROP FOREIGN KEY fk_sys_user_group_group_id;
-- ALTER TABLE sys_user_dept ADD CONSTRAINT fk_sys_user_dept_dept_id 
-- FOREIGN KEY (dept_id) REFERENCES sys_dept(id);

-- 5. 更新索引名称（如需要）
-- ALTER TABLE sys_user_dept DROP INDEX idx_group_id;
-- ALTER TABLE sys_user_dept ADD INDEX idx_dept_id (dept_id);

-- ============================================
-- 验证脚本（执行后检查）
-- ============================================

-- 检查表是否正确重命名
SELECT TABLE_NAME FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ('sys_dept', 'sys_user_dept');

-- 检查列是否正确重命名
SELECT COLUMN_NAME FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user_dept' AND COLUMN_NAME = 'dept_id';

-- ============================================
-- 回滚脚本（如需要回滚）
-- ============================================

-- ALTER TABLE sys_dept RENAME TO sys_group;
-- ALTER TABLE sys_user_dept RENAME TO sys_user_group;
-- ALTER TABLE sys_user_group CHANGE dept_id group_id BIGINT NOT NULL;