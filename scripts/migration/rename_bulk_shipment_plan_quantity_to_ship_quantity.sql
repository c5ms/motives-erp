-- 将 bulk_shipment 表列 plan_quantity 重命名为 ship_quantity（走货数量）

ALTER TABLE bulk_shipment
CHANGE COLUMN plan_quantity ship_quantity INT NULL COMMENT '走货数量';
