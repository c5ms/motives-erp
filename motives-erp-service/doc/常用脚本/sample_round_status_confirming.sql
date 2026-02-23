-- 将 result 为 PENDING 或 REVISE 的已完成轮次改为确认中
UPDATE sample_round SET status = 'CONFIRMING' WHERE status = 'COMPLETED' AND result IN ('PENDING', 'REVISE', 'NEED_REVISION');
