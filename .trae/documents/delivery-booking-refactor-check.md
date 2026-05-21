# DeliveryBooking → LogisticsAcceptance 重构命名检查

## 背景
`DeliveryBooking` 已重命名为 `LogisticsAcceptance`（物流受理），但代码中仍存在 `DELIVERY_BOOKING_SETTLEMENT` 等遗留命名需要更新。

## 重要提醒
`PaymentRequest.biz` 字段使用 `@Enumerated(EnumType.STRING)`，数据库中存储的是枚举名称字符串。修改枚举名称需要同步更新数据库数据。

## 需要修改的文件

### 后端 Java 文件

| 文件 | 当前值 | 应改为 |
|------|--------|--------|
| `PaymentRequestBiz.java` | `DELIVERY_BOOKING_SETTLEMENT` | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |
| `DomainConstants.java` | `BIZ_DELIVERY_BOOKING` | `BIZ_LOGISTICS_ACCEPTANCE` (已标记 @Deprecated) |
| `DomainConstants.java` | `BIZ_DELIVERY_BOOKING_SETTLEMENT` | `BIZ_LOGISTICS_ACCEPTANCE_SETTLEMENT` (已标记 @Deprecated) |
| `PaymentRequest.java` | `DELIVERY_BOOKING_SETTLEMENT` | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |
| `PaymentRequestService.java` | `DELIVERY_BOOKING_SETTLEMENT` (4处) | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |
| `PaymentRequestConverter.java` | `DELIVERY_BOOKING_SETTLEMENT` | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |

### 前端 TypeScript/Vue 文件

| 文件 | 当前值 | 应改为 |
|------|--------|--------|
| `PaymentRequestBiz.ts` | `DELIVERY_BOOKING_SETTLEMENT` | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |
| `PaymentRequestEdit.vue` | `DELIVERY_BOOKING_SETTLEMENT` (2处) | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |
| `LogisticsSettlementEdit.vue` | `DELIVERY_BOOKING_SETTLEMENT` | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |
| `PaymentRequestMgr.vue` | `DELIVERY_BOOKING_SETTLEMENT` | `LOGISTICS_ACCEPTANCE_SETTLEMENT` |

### 数据库迁移脚本

需要创建新的迁移脚本来更新 `payment_request` 表中的 `biz` 字段值：

```sql
UPDATE payment_request SET biz = 'LOGISTICS_ACCEPTANCE_SETTLEMENT' WHERE biz = 'DELIVERY_BOOKING_SETTLEMENT';
```

## 实施步骤

1. 创建数据库迁移脚本 `V2026.05.19__rename_delivery_booking_settlement.sql`
2. 修改后端枚举 `PaymentRequestBiz.java`
3. 修改后端常量 `DomainConstants.java`
4. 修改后端实体 `PaymentRequest.java`
5. 修改后端服务 `PaymentRequestService.java`
6. 修改后端转换器 `PaymentRequestConverter.java`
7. 修改前端枚举 `PaymentRequestBiz.ts`
8. 修改前端组件 `PaymentRequestEdit.vue`
9. 修改前端组件 `LogisticsSettlementEdit.vue`
10. 修改前端组件 `PaymentRequestMgr.vue`
11. 验证：运行前端类型检查和后端测试

## 文件路径

### 后端
- `motives-erp-service/src/main/java/com/motiveschina/erp/domain/financial/payment/PaymentRequestBiz.java`
- `motives-erp-service/src/main/java/com/motiveschina/erp/domain/core/constants/DomainConstants.java`
- `motives-erp-service/src/main/java/com/motiveschina/erp/domain/financial/payment/PaymentRequest.java`
- `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/PaymentRequestService.java`
- `motives-erp-service/src/main/java/com/motiveschina/erp/application/converter/PaymentRequestConverter.java`

### 前端
- `motives-erp-ui/src/application/model/enums/PaymentRequestBiz.ts`
- `motives-erp-ui/src/application/view/domain/payment/PaymentRequestEdit.vue`
- `motives-erp-ui/src/application/view/domain/settlement/LogisticsSettlementEdit.vue`
- `motives-erp-ui/src/application/view/manager/PaymentRequestMgr.vue`
