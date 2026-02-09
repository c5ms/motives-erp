-- 出运申请状态枚举变更：MERGED/IN_PROGRESS 改为 ONGOING，新增 DELIVERED
-- 若表中已有 status='MERGED' 或 'IN_PROGRESS' 的数据，需先执行以下更新再部署新代码

UPDATE delivery_request SET status = 'ONGOING' WHERE status IN ('MERGED', 'IN_PROGRESS');
