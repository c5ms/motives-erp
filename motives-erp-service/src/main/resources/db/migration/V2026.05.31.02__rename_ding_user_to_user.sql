-- 重命名 sys_ding_user 表为 sys_user
ALTER TABLE sys_ding_user RENAME TO sys_user;

-- 重命名字段：user_id → ding_user_id
ALTER TABLE sys_user RENAME COLUMN user_id TO ding_user_id;

-- 重命名字段：union_id → ding_union_id
ALTER TABLE sys_user RENAME COLUMN union_id TO ding_union_id;

-- 重命名字段：dept_id → ding_dept_id
ALTER TABLE sys_user RENAME COLUMN dept_id TO ding_dept_id;

-- 添加唯一约束（防止重复同步）
ALTER TABLE sys_user ADD CONSTRAINT uk_ding_user_id UNIQUE (ding_user_id);