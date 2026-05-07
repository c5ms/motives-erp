-- ShipmentCostLedger: isOverseas → ownerRegion, region → productionRegion

-- Step 1: 新增owner_region列
ALTER TABLE shipment_cost_ledger ADD COLUMN owner_region VARCHAR(20) DEFAULT 'DOMESTIC';

-- Step 2: 数据迁移（is_overseas → owner_region）
UPDATE shipment_cost_ledger 
SET owner_region = CASE WHEN is_overseas = true THEN 'OVERSEAS' ELSE 'DOMESTIC' END;

-- Step 3: 删除is_overseas列（破坏性改动）
ALTER TABLE shipment_cost_ledger DROP COLUMN is_overseas;

-- Step 4: production_region列已存在，无需改动 ✅