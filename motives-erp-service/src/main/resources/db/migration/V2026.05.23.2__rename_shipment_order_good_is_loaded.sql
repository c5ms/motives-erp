-- ShipmentOrderGood 字段重命名：is_loaded → is_stocked
ALTER TABLE shipment_order_good CHANGE is_loaded is_stocked BOOLEAN NOT NULL DEFAULT FALSE;
