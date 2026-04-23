-- 迁移脚本：将 bulk_shipment_company_cost 表的 company_type 字段改为 is_overseas
-- 业务含义：CompanyType.DOMESTIC → isOverseas=false, CompanyType.FOREIGN → isOverseas=true

-- 步骤1：添加新字段 is_overseas
ALTER TABLE bulk_shipment_company_cost 
  ADD COLUMN is_overseas TINYINT(1) DEFAULT 0 COMMENT '是否国外公司';

-- 步骤2：数据迁移（DOMESTIC → 0, FOREIGN → 1）
UPDATE bulk_shipment_company_cost 
  SET is_overseas = CASE 
    WHEN company_type = 'DOMESTIC' THEN 0 
    WHEN company_type = 'FOREIGN' THEN 1 
    ELSE 0 
  END;

-- 步骤3：删除旧字段 company_type
ALTER TABLE bulk_shipment_company_cost 
  DROP COLUMN company_type;