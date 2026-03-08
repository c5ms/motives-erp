-- 一订单一排产：production_schedule 与 bulk_order 1:1，bulk_order_id 唯一
-- 执行前若有同一 bulk_order_id 多行需先清洗，再执行本脚本
-- MySQL

ALTER TABLE production_schedule
  ADD UNIQUE KEY UK_production_schedule_bulk_order_id (bulk_order_id);
