# DeliveryRequest → ShipmentOrder 重构命名检查

## 背景

`DeliveryRequest` 已重命名为 `ShipmentOrder`（出运委托），但代码中仍存在 `DELIVERY_REQUEST` 等遗留命名需要更新。

## 需要修改的文件

### 后端 Java 文件

| 文件                          | 当前值                                    | 应改为                                  |
| --------------------------- | -------------------------------------- | ------------------------------------ |
| `DomainConstants.java`      | `BIZ_DELIVERY_REQUEST`                 | `BIZ_SHIPMENT_ORDER`                 |
| `ShipmentOrderService.java` | `DomainConstants.BIZ_DELIVERY_REQUEST` | `DomainConstants.BIZ_SHIPMENT_ORDER` |

### 前端 TypeScript 文件

| 文件                 | 当前值                                | 应改为                              |
| ------------------ | ---------------------------------- | -------------------------------- |
| `SystemPages.ts`   | `delivery_request_mgr`             | `shipment_order_mgr`             |
| `AppDescriptor.ts` | `SystemPages.delivery_request_mgr` | `SystemPages.shipment_order_mgr` |

## 实施步骤

1. 修改后端常量 `DomainConstants.java`
2. 修改后端服务 `ShipmentOrderService.java`
3. 修改前端页面标识 `SystemPages.ts`
4. 修改前端路由配置 `AppDescriptor.ts`
5. 验证：运行前端类型检查和后端编译

## 文件路径

### 后端

* `motives-erp-service/src/main/java/com/motiveschina/erp/domain/core/constants/DomainConstants.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentOrderService.java`

### 前端

* `motives-erp-ui/src/application/common/SystemPages.ts`

* `motives-erp-ui/src/application/AppDescriptor.ts`

## 注意事项

* `BIZ_DELIVERY_REQUEST` 常量值 `"CYWT"` 保持不变，只修改常量名

* 页面标识 `delivery_request_mgr` 改为 `shipment_order_mgr`，需确保没有其他地方硬编码使用该字符串

* 数据库迁移脚本和历史文档不需要修改

