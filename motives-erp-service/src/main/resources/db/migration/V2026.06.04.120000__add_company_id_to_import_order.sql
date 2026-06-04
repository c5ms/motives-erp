-- 添加往来账户字段到进口单
-- 业务背景：进口单需要指定业务主体（往来账户），必填且创建后不可修改

-- 1. 添加 company_id 列（暂时允许 NULL）
ALTER TABLE import_order ADD COLUMN company_id BIGINT NULL COMMENT '往来账户（业务主体）';

-- 2. 添加外键约束
ALTER TABLE import_order ADD CONSTRAINT fk_import_order_company 
    FOREIGN KEY (company_id) REFERENCES company(id);

-- 3. 为已有记录设置默认 Company（查询第一个启用的公司）
-- 注意：如果 import_order 表已有数据，需要先设置默认值，再改为 NOT NULL
UPDATE import_order 
SET company_id = (SELECT id FROM company WHERE status = 'ENABLED' LIMIT 1)
WHERE company_id IS NULL;

-- 4. 改为 NOT NULL 约束
ALTER TABLE import_order MODIFY COLUMN company_id BIGINT NOT NULL COMMENT '往来账户（业务主体），必填，创建后不可修改';