# 采购合同术语整改计划

## 一、整改目标

将代码中"采购合同"相关术语统一修改为"采购单"，明确业务概念：
- **采购单**：核心业务实体，采购的执行载体
- **采购合同**：采购单生成的附加法律文件（仅在此场景保留该术语）

## 二、术语映射规则

| 原术语 | 新术语 | 说明 |
|--------|--------|------|
| 采购合同 | 采购单 | PurchaseOrder 的中文描述 |
| 合同条目 | 采购单条目 | PurchaseOrderEntry 的中文描述 |
| 合同编号 | 采购单号 | orderNo 字段的中文描述 |
| 合同行号 | 采购单行号 | orderEntryId 字段的中文描述 |
| 合同ID | 采购单ID | orderId 字段的中文描述 |

**保留"采购合同"的场景**：
- `ClauseType.PURCHASE_CONTRACT` 枚举值（合同条款类型）
- `PurchaseOrderGenerator` 生成采购合同文件的功能描述
- 审批流程中生成的物理合同文件

## 三、修改范围

### 3.1 领域层实体（Domain）

| 文件 | 修改内容 |
|------|---------|
| `domain/material/purchase/PurchaseOrder.java` | 添加类注释"采购单" |
| `domain/material/purchase/PurchaseOrderEntry.java` | 修改注释"采购单条目" |
| `domain/material/receive/MaterialReceipt.java` | 修改注释"一个采购单可以登记多个收料单" |
| `domain/financial/material/MaterialInboundLedger.java` | 修改字段注释 |
| `domain/financial/material/MaterialIntercompanyLedger.java` | 修改字段注释 |
| `domain/core/constants/DomainConstants.java` | 修改注释 |
| `domain/inventory/transfer/MaterialTransferScheduleStatus.java` | 修改注释 |

### 3.2 应用层 Model（DTO/VO/Query/Command）

| 文件 | 修改内容 |
|------|---------|
| `application/model/dto/PurchaseOrderDto.java` | Schema: "采购单" |
| `application/model/dto/PurchaseOrderEntryDto.java` | Schema: "采购单条目" |
| `application/model/dto/PurchaseOrderEntryVo.java` | Schema: "采购单条目简单信息" |
| `application/model/dto/PurchaseOrderVo.java` | Schema: "采购单简单信息" |
| `application/model/dto/MaterialShipmentDto.java` | Schema: "采购单ID"、"采购单" |
| `application/model/dto/PaymentRequestAdvanceOffsetDto.java` | Schema: "预付款关联采购单ID" |
| `application/model/query/PurchaseOrderQuery.java` | Schema: "采购单查询条件" |
| `application/model/command/PurchaseOrderUpdateClauseCommand.java` | Schema: "采购单条款更新命令" |
| 其他涉及"合同"字样的 DTO/VO | 统一修改为"采购单" |

### 3.3 应用层 Service/Controller

| 文件 | 修改内容 |
|------|---------|
| `application/service/MaterialReceiptService.java` | 错误信息"采购单不存在" |
| `application/service/PaymentRequestService.java` | 错误信息"采购单未生效" |
| `application/service/DeliveryRequestService.java` | 错误信息和注释 |
| `application/service/DeliveryBookingService.java` | 错误信息 |
| `application/controller/PurchaseOrderController.java` | Tag: "采购单管理" |
| `application/controller/PaymentRequestController.java` | Operation 描述 |
| `application/controller/MaterialReceiptController.java` | 相关注释 |

### 3.4 应用层 Manager/Action

| 文件 | 修改内容 |
|------|---------|
| `application/manager/PurchaseManager.java` | 注释"采购单" |
| `application/manager/review/PurchaseOrderReviewHandler.java` | BUSINESS_TYPE 和相关描述 |
| `application/manager/contract/PurchaseOrderGenerator.java` | 保留"采购合同文件"描述 |
| `application/actions/PurchaseOrderAction.java` | 注释"采购单权限控制类" |

## 四、执行步骤

### 步骤 1：修改领域层实体注释
- 修改 `PurchaseOrder.java`、`PurchaseOrderEntry.java`、`MaterialReceipt.java` 等核心实体
- 修改 `MaterialInboundLedger.java`、`MaterialIntercompanyLedger.java` 等关联实体

### 步骤 2：修改应用层 Model
- 批量修改 DTO/VO 的 Schema 描述
- 批量修改 Query/Command 的 Schema 描述

### 步骤 3：修改应用层 Service/Controller
- 修改错误信息中的"采购合同"
- 修改 Controller 的 Tag 和 Operation 描述

### 步骤 4：修改应用层 Manager/Action
- 修改业务逻辑注释
- 修改审批流程描述

### 步骤 5：验证编译
- 执行后端编译测试
- 确保无遗漏

## 五、注意事项

1. **保留场景**：生成物理合同文件的功能保留"采购合同"术语
2. **枚举值**：`ClauseType.PURCHASE_CONTRACT` 保留不变
3. **数据库字段**：本次只修改注释和描述，不修改数据库字段名
4. **前端同步**：后端修改完成后，需要同步检查前端是否有对应的中文描述需要修改

## 六、预期结果

- 所有 Schema 描述统一使用"采购单"
- 所有类注释、方法注释统一使用"采购单"
- 所有错误信息统一使用"采购单"
- 代码术语与业务概念保持一致
