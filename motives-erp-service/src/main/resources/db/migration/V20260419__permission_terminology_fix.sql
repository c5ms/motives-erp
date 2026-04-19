-- 权限命名统一：privileges → permissions
-- 将 sys_role 表字段从 privileges 改回 permissions，统一前后端命名

ALTER TABLE sys_role CHANGE COLUMN privileges permissions TEXT;