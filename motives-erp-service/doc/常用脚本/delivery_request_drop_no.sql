-- 出运申请不再使用编号，仅用 ID 标识

ALTER TABLE delivery_request DROP COLUMN no;
