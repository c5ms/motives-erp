-- Material：报关品名(customs_name) 改为 加工方式(technique)
-- 若表内已是 technique 列可跳过。执行前请备份。适用于 MySQL。

ALTER TABLE com_material CHANGE COLUMN customs_name technique VARCHAR(200);
