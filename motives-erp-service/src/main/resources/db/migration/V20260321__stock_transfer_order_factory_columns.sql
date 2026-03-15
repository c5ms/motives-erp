-- 调拨单增加调出工厂、调入工厂
ALTER TABLE stock_transfer_order ADD COLUMN original_factory_id BIGINT NULL;
ALTER TABLE stock_transfer_order ADD COLUMN receive_factory_id BIGINT NULL;
ALTER TABLE stock_transfer_order
    ADD CONSTRAINT fk_stock_transfer_order_original_factory FOREIGN KEY (original_factory_id) REFERENCES sys_factory(id);
ALTER TABLE stock_transfer_order
    ADD CONSTRAINT fk_stock_transfer_order_receive_factory FOREIGN KEY (receive_factory_id) REFERENCES sys_factory(id);
