-- MVP: 物料开发申请 + 开发需求 两表（若使用 JPA 自动建表可忽略）
-- material_dev_apply: 业务部门提交的申请
CREATE TABLE IF NOT EXISTS material_dev_apply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    create_by BIGINT,
    create_at DATETIME,
    update_by BIGINT,
    update_at DATETIME,
    `no` VARCHAR(50) UNIQUE,
    category VARCHAR(20),
    customer_id BIGINT,
    requirement VARCHAR(1000),
    style_no VARCHAR(100),
    required_delivery_date DATE,
    status VARCHAR(20) DEFAULT 'DRAFT',
    remark VARCHAR(500)
);

-- material_dev_request: 由申请生成的开发需求，采购部门执行
CREATE TABLE IF NOT EXISTS material_dev_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT DEFAULT 0,
    create_by BIGINT,
    create_at DATETIME,
    update_by BIGINT,
    update_at DATETIME,
    apply_id BIGINT,
    category VARCHAR(20),
    customer_id BIGINT,
    style_no VARCHAR(100),
    required_delivery_date DATE,
    development_start_date DATETIME,
    development_completed_date DATETIME,
    status VARCHAR(20) DEFAULT 'PENDING',
    completed_material_id BIGINT,
    remark VARCHAR(500)
);
