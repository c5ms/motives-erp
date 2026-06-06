-- 用户采购职责表增加部门维度
-- 业务背景：用户在不同部门可以设置不同的采购岗位，按部门隔离权限

-- 添加部门字段（先允许 NULL，后续逐步迁移后改为 NOT NULL）
ALTER TABLE sys_purchase_responsibility ADD COLUMN dept_id BIGINT COMMENT '部门ID';

-- 创建索引
CREATE INDEX idx_purchase_resp_dept ON sys_purchase_responsibility(dept_id);
CREATE INDEX idx_purchase_resp_user_dept ON sys_purchase_responsibility(user_id, dept_id);

-- 添加唯一约束（需要先填充数据再添加，或者删除重复数据）
-- 注意：如果历史数据 dept_id 为空，可能导致约束失败，请先处理历史数据
ALTER TABLE sys_purchase_responsibility ADD CONSTRAINT uk_user_dept_position UNIQUE (user_id, dept_id, position_id);
