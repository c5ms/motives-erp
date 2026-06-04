-- 删除汇率和税金字段（所有采购都是美元，无需汇率转换和税金计算）
-- 业务背景：公司采购固定为美元，无需汇率转换；税金计算移除，简化业务流程

-- 1. 删除 MaterialImport 的汇率和税金字段
ALTER TABLE material_import DROP COLUMN exchange_rate;
ALTER TABLE material_import DROP COLUMN tariff_rate;
ALTER TABLE material_import DROP COLUMN tariff_amount;

-- 2. 删除 ImportOrder 的税金汇总字段
ALTER TABLE import_order DROP COLUMN total_tariff_amount;

-- 3. 更新注释说明（美元采购）
ALTER TABLE material_import MODIFY COLUMN purchase_currency VARCHAR(20) COMMENT '采购币种（固定为USD美元）';
ALTER TABLE material_import MODIFY COLUMN contract_unit_price DECIMAL(20,4) COMMENT '合同单价（美元）';
ALTER TABLE material_import MODIFY COLUMN customs_unit_price DECIMAL(20,4) COMMENT '报关单价（美元）= 合同单价（美元）';
ALTER TABLE material_import MODIFY COLUMN total_amount DECIMAL(20,4) COMMENT '总金额（美元）';

ALTER TABLE import_order MODIFY COLUMN total_amount DECIMAL(20,4) COMMENT '总金额（美元）';