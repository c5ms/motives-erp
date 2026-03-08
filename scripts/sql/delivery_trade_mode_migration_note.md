# 报关模式（trade_mode）枚举迁移说明

## 变更说明

`DeliveryTradeMode` 已从「运输模式」重构为「报关模式」，枚举仅保留三项：

- **IMPORT**：进口
- **EXPORT**：出口
- **NO_DECLARATION**：不报关

已移除：**DOMESTIC**（境内运输）、**OVERSEAS**（境外运输）。

## 数据迁移建议

若表 `delivery_booking`、`delivery_request` 等中已有 `trade_mode = 'DOMESTIC'` 或 `trade_mode = 'OVERSEAS'`：

1. **建议**：在部署前将历史数据迁移为上述三项之一（EXPORT / IMPORT / NO_DECLARATION），否则前端展示可能为空白或异常。
2. **迁移示例**（按业务含义自行选择目标值）：
   - `DOMESTIC` → 建议 `NO_DECLARATION` 或 `EXPORT`（视业务定）
   - `OVERSEAS` → 建议 `EXPORT` 或 `IMPORT`（视业务定）

```sql
-- 示例：将 DOMESTIC 改为 NO_DECLARATION，OVERSEAS 改为 EXPORT（请按实际业务调整）
-- UPDATE delivery_booking SET trade_mode = 'NO_DECLARATION' WHERE trade_mode = 'DOMESTIC';
-- UPDATE delivery_booking SET trade_mode = 'EXPORT' WHERE trade_mode = 'OVERSEAS';
-- UPDATE delivery_request SET trade_mode = 'NO_DECLARATION' WHERE trade_mode = 'DOMESTIC';
-- UPDATE delivery_request SET trade_mode = 'EXPORT' WHERE trade_mode = 'OVERSEAS';
```

执行前请先查询受影响行数并备份。
