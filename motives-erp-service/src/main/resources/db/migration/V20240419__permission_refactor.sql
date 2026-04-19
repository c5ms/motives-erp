-- 权限管理重构数据库迁移脚本
-- 执行顺序：V1 → V2 → V3 → V4 → V5 → V6

-- V1: sys_role 表字段重命名 permissions → privileges
ALTER TABLE sys_role CHANGE COLUMN permissions privileges TEXT;

-- V2: sys_ding_user_role 表重命名为 sys_user_role，列名修改
ALTER TABLE sys_ding_user_role RENAME TO sys_user_role;
ALTER TABLE sys_user_role CHANGE COLUMN ding_user_id user_id BIGINT NOT NULL;

-- V3: sys_purchase_role 表重命名为 sys_purchase_position
ALTER TABLE sys_purchase_role RENAME TO sys_purchase_position;

-- V4: sys_ding_user_purchase_role 表重命名为 sys_user_purchase_responsibility，列名修改
ALTER TABLE sys_ding_user_purchase_role RENAME TO sys_user_purchase_responsibility;
ALTER TABLE sys_user_purchase_responsibility CHANGE COLUMN ding_user_id user_id BIGINT NOT NULL;
ALTER TABLE sys_user_purchase_responsibility CHANGE COLUMN purchase_role_id position_id BIGINT NOT NULL;

-- V5: bulk_bom_material 表字段重命名 purchase_role_id → position_id
ALTER TABLE bulk_bom_material CHANGE COLUMN purchase_role_id position_id BIGINT;

-- V6: material_purchase_schedule 表字段重命名 purchase_role_id → position_id
ALTER TABLE material_purchase_schedule CHANGE COLUMN purchase_role_id position_id BIGINT;