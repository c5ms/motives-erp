-- 大货订单高级查询视图
-- 目标：通览整个订单的所有 1-1 关联数据 ID
-- 只保留 id 和 no 字段

CREATE OR REPLACE VIEW v_bulk_order_advanced AS
SELECT
    -- 大货订单
    bo.id AS bulk_order_id,
    bo.no AS bulk_order_no,

    -- 1-1 关联：预算明细（UNIQUE 约束）
    bbi.id AS budget_item_id,

    -- 1-1 关联：BOM
    bb.id AS bom_id,
    bb.no AS bom_no,

    -- 1-1 关联：预算头
    bb2.id AS budget_id,
    bb2.no AS budget_no,

    -- 1-1 关联：报价
    bq.id AS quotation_id,
    bq.no AS quotation_no,

    -- 1-1 关联：款式
    bs.id AS style_id,
    bs.no AS style_no,

    -- 1-1 关联：客户
    sc.id AS customer_id,
    sc.code AS customer_code,

    -- 1-1 关联：工厂
    sf.id AS factory_id,
    sf.code AS factory_code,

    -- 1-1 关联：工艺
    bt.id AS technic_id,
    bt.no AS technic_no,

    -- 1-1 关联：生产计划
    ps.id AS production_schedule_id,

    -- 1-1 关联：部门
    sdd.id AS dept_id

FROM bulk_order bo
-- 1-1 关联：预算明细（有 UNIQUE 约束）
LEFT JOIN bulk_budget_item bbi ON bo.budget_item_id = bbi.id
-- 1-1 关联：BOM
LEFT JOIN bulk_bom bb ON bo.bom_id = bb.id
-- 1-1 关联：预算头
LEFT JOIN bulk_budget bb2 ON bo.budget_id = bb2.id
-- 1-1 关联：报价
LEFT JOIN bulk_quotation bq ON bo.quotation_id = bq.id
-- 1-1 关联：款式
LEFT JOIN sys_style bs ON bo.style_id = bs.id
-- 1-1 关联：客户
LEFT JOIN sys_customer sc ON bo.customer_id = sc.id
-- 1-1 关联：工厂
LEFT JOIN sys_factory sf ON bo.factory_id = sf.id
-- 1-1 关联：工艺
LEFT JOIN bulk_technic bt ON bo.technic_id = bt.id
-- 1-1 关联：生产计划
LEFT JOIN production_schedule ps ON bo.production_schedule_id = ps.id
-- 1-1 关联：部门
LEFT JOIN sys_ding_dept sdd ON bo.dept_id = sdd.id;
