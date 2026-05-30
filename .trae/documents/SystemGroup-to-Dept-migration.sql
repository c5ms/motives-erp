-- SystemGroup → Dept 数据库迁移脚本
-- 执行前请备份数据库
-- 生产环境需 DBA 审核

-- ============================================
-- 阶段一：表重命名
-- ============================================

-- 重命名 sys_group 表为 sys_dept
ALTER TABLE sys_group RENAME TO sys_dept;

-- 重命名 sys_user_group 表为 sys_user_dept
ALTER TABLE sys_user_group RENAME TO sys_user_dept;

-- ============================================
-- 阶段二：列重命名
-- ============================================

-- 重命名 sys_user_dept 表中的 system_group_id 列为 dept_id
ALTER TABLE sys_user_dept CHANGE system_group_id dept_id BIGINT NOT NULL;

-- ============================================
-- 阶段三：外键约束更新（如有）
-- ============================================

-- 注意：如果存在外键约束，需要先删除再重建
-- 示例（具体约束名需根据实际数据库查询）：
-- ALTER TABLE sys_user_dept DROP FOREIGN KEY fk_system_group;
-- ALTER TABLE sys_user_dept ADD CONSTRAINT fk_dept FOREIGN KEY (dept_id) REFERENCES sys_dept(id);

-- ============================================
-- 阶段四：索引更新（如有）
-- ============================================

-- 注意：如果存在以 system_group_id 命名的索引，需要重建
-- 示例（具体索引名需根据实际数据库查询）：
-- DROP INDEX idx_system_group_id ON sys_user_dept;
-- CREATE INDEX idx_dept_id ON sys_user_dept(dept_id);

-- ============================================
-- 验证查询
-- ============================================

-- 验证表结构
-- DESCRIBE sys_dept;
-- DESCRIBE sys_user_dept;

-- 验证数据完整性
-- SELECT COUNT(*) FROM sys_dept;
-- SELECT COUNT(*) FROM sys_user_dept;