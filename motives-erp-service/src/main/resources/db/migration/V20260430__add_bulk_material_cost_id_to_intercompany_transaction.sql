ALTER TABLE material_intercompany_ledger_transaction 
ADD COLUMN bulk_material_cost_id BIGINT COMMENT '大货物料成本ID，用于关联走货成本明细';