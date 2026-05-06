-- 1. PurchaseOrder 外键列重命名
ALTER TABLE bulk_material_cost CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE material_intercompany_ledger CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE material_inbound_ledger CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE material_receipt CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_order_entry CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE material_shipment CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_order_fee CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_schedule CHANGE COLUMN order_id purchase_order_id BIGINT NULL;
ALTER TABLE purchase_settlement CHANGE COLUMN contract_id purchase_order_id BIGINT NULL;

-- 2. PurchaseOrderEntry 外键列重命名
ALTER TABLE material_batch CHANGE COLUMN contract_entry_id purchase_order_entry_id BIGINT NULL;
ALTER TABLE purchase_schedule CHANGE COLUMN order_entry_id purchase_order_entry_id BIGINT NULL;

-- 3. PurchaseSettlement 外键列重命名
ALTER TABLE bulk_material_cost CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_inbound_ledger CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_receipt CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE material_batch CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;
ALTER TABLE purchase_settlement_fee CHANGE COLUMN settlement_id purchase_settlement_id BIGINT NULL;

-- 4. ProductionSchedule 外键列重命名
ALTER TABLE production_report CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;
ALTER TABLE production_material_request CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;
ALTER TABLE production_contract_fee CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;
ALTER TABLE production_schedule_item CHANGE COLUMN schedule_id production_schedule_id BIGINT NULL;

-- 5. ProductionSettlement 外键列重命名
ALTER TABLE production_settlement_fee CHANGE COLUMN settlement_id production_settlement_id BIGINT NULL;

-- 6. DeliveryBookingSettlement 外键列重命名
ALTER TABLE delivery_booking_settlement_fee CHANGE COLUMN settlement_id delivery_booking_settlement_id BIGINT NULL;
ALTER TABLE delivery_booking_fee CHANGE COLUMN settlement_id delivery_booking_settlement_id BIGINT NULL;

-- 7. PaymentRequest 外键列重命名
ALTER TABLE payment_request CHANGE COLUMN material_purchase_contract_id purchase_order_id BIGINT NULL;
