# 前端 Service 迁移到 Action 机制计划

## 一、背景分析

### 1.1 现状

**前端 Service 机制**：
- 位置：`motives-erp-ui/src/application/service/`
- 数量：43 个 Service 文件
- 职责：基于 DTO 状态字段进行前端权限判断
- 问题：权限逻辑前后端重复定义，维护成本高

**后端 Action 机制**：
- 位置：`motives-erp-service/src/main/java/com/motiveschina/erp/application/actions/`
- 数量：11 个 Action + 11 个 ActionChecker
- 职责：基于实体状态计算操作权限
- 优势：权限逻辑统一管理，支持复杂业务规则

### 1.2 目标

将前端 Service 权限判断逻辑迁移到后端 Action 机制，实现：
1. 权限逻辑后端统一管理
2. 前端通过 DTO 的 `$action` 字段获取权限
3. 删除前端 service 目录

---

## 二、迁移范围

### 2.1 前端 Service 清单（43 个）

| 序号 | Service 文件 | 权限方法 | 后端 Action 状态 |
|------|-------------|---------|-----------------|
| 1 | BizDictService.ts | canDelete, canEdit, canSubmit, canEnable, canDisable | ❌ 待创建 |
| 2 | BulkBomService.ts | 待分析 | ❌ 待创建 |
| 3 | BulkBudgetService.ts | 待分析 | ❌ 待创建 |
| 4 | BulkMaterialService.ts | 待分析 | ❌ 待创建 |
| 5 | BulkOrderService.ts | canSchedule | ✅ 已有 |
| 6 | BulkQuotationService.ts | 待分析 | ❌ 待创建 |
| 7 | BulkShipmentCostService.ts | 待分析 | ✅ 已有 |
| 8 | BulkTechnicService.ts | 待分析 | ❌ 待创建 |
| 9 | ClauseService.ts | 待分析 | ❌ 待创建 |
| 10 | CompanyService.ts | 待分析 | ❌ 待创建 |
| 11 | CustomerService.ts | canEdit, canDelete, canSubmit, canEnable, canDisable | ❌ 待创建 |
| 12 | DeliveryBookingService.ts | canEdit, canDelete, canSubmit, canRevoke, canAddRequests, canMarkBooked, canCancelBooked, canMarkCargoReady, canCancelCargoReady, canMarkShipped, canCancelShipped, canMarkDelivered | ❌ 待创建 |
| 13 | DeliveryRequestService.ts | 待分析 | ❌ 待创建 |
| 14 | DingDingService.ts | 待分析 | ❌ 待创建 |
| 15 | FactoryService.ts | 待分析 | ❌ 待创建 |
| 16 | ForwarderService.ts | 待分析 | ❌ 待创建 |
| 17 | InvoiceMatchRequestService.ts | 待分析 | ❌ 待创建 |
| 18 | InvoiceService.ts | 待分析 | ❌ 待创建 |
| 19 | LogisticsBillRequestService.ts | 待分析 | ❌ 待创建 |
| 20 | MaterialDevOrderService.ts | 待分析 | ❌ 待创建 |
| 21 | MaterialPurchaseOrderService.ts | canEdit, canDelete, canSubmit, canRevoke | ❌ 待创建 |
| 22 | MaterialPurchaseReceiptService.ts | 待分析 | ✅ 已有 |
| 23 | MaterialPurchaseScheduleService.ts | 待分析 | ❌ 待创建 |
| 24 | MaterialPurchaseSettlementService.ts | 待分析 | ✅ 已有 |
| 25 | MaterialRegisterOrderService.ts | 待分析 | ❌ 待创建 |
| 26 | MaterialSampleOrderService.ts | 待分析 | ❌ 待创建 |
| 27 | MaterialService.ts | 待分析 | ❌ 待创建 |
| 28 | MaterialTransferScheduleService.ts | 待分析 | ❌ 待创建 |
| 29 | OtherFeeService.ts | 待分析 | ❌ 待创建 |
| 30 | ProductionMaterialReturnService.ts | 待分析 | ❌ 待创建 |
| 31 | ProductionScheduleService.ts | canEdit, canDelete | ✅ 已有 |
| 32 | ProductionTransferService.ts | 待分析 | ❌ 待创建 |
| 33 | SampleOrderDeliveryService.ts | 待分析 | ❌ 待创建 |
| 34 | SampleOrderReceiptService.ts | 待分析 | ❌ 待创建 |
| 35 | SampleOrderService.ts | 待分析 | ❌ 待创建 |
| 36 | SampleProductionScheduleService.ts | 待分析 | ❌ 待创建 |
| 37 | SampleUsageService.ts | 待分析 | ❌ 待创建 |
| 38 | ShipmentService.ts | 待分析 | ❌ 待创建 |
| 39 | StockCollateOrderService.ts | 待分析 | ❌ 待创建 |
| 40 | StockTransferOrderService.ts | 待分析 | ❌ 待创建 |
| 41 | StyleService.ts | 待分析 | ❌ 待创建 |
| 42 | SupplierService.ts | 待分析 | ❌ 待创建 |
| 43 | ThirdCompanyService.ts | 待分析 | ❌ 待创建 |
| 44 | VasBomService.ts | canEdit, canDelete, canSubmit, canCalculateMaterialRequest, canEditItems, isClosed | ✅ 已有 |
| 45 | WarehouseService.ts | 待分析 | ❌ 待创建 |

### 2.2 已有后端 Action 清单（11 个）

| Action | ActionChecker | 状态 |
|--------|--------------|------|
| BulkOrderAction | BulkOrderActionChecker | ✅ 完成 |
| BulkShipmentCostAction | BulkShipmentCostActionChecker | ✅ 完成 |
| DeliveryBookingSettlementAction | DeliveryBookingSettlementActionChecker | ✅ 完成 |
| MaterialPurchaseContractAction | MaterialPurchaseContractActionChecker | ✅ 完成 |
| MaterialPurchaseReceiptAction | MaterialPurchaseReceiptActionChecker | ✅ 完成 |
| MaterialPurchaseSettlementAction | MaterialPurchaseSettlementActionChecker | ✅ 完成 |
| PaymentRequestAction | PaymentRequestActionChecker | ✅ 完成 |
| ProductionContractAction | ProductionContractActionChecker | ✅ 完成 |
| ProductionScheduleAction | ProductionScheduleActionChecker | ✅ 完成 |
| ProductionSettlementAction | ProductionSettlementActionChecker | ✅ 完成 |
| VasBomAction | VasBomActionChecker | ✅ 完成 |

---

## 三、迁移方案

### 3.1 技术方案

#### 后端 Action 机制

```
┌─────────────────────────────────────────────────────────────┐
│  Controller                                                  │
│  └── 调用 ActionManager.authorize(entity)                    │
│      └── 返回 Action 对象（包含所有权限字段）                  │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  ActionManager                                               │
│  └── 遍历所有 ActionChecker                                  │
│      └── 找到支持该实体类型的 ActionChecker                   │
│          └── 调用 ActionChecker.doAuthorize(entity)          │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│  XxxActionChecker extends AbstractActionChecker             │
│  └── doAuthorize(entity) {                                   │
│          var action = new XxxAction();                       │
│          action.setEdit(Allow.allowWhen(condition, reason));│
│          action.setSubmit(Allow.allowWhen(condition));      │
│          return action;                                      │
│      }                                                       │
└─────────────────────────────────────────────────────────────┘
```

#### 前端使用方式

```typescript
// 旧方式（Service）
import XxxService from '@/application/service/XxxService.ts';
const canEdit = XxxService.canEdit(dto);

// 新方式（$action）
const canEdit = dto.$action?.edit ?? false;
```

### 3.2 迁移步骤

每个 Service 迁移包含以下步骤：

#### Step 1：分析前端 Service

- 读取 Service 文件，提取所有权限方法
- 分析权限判断逻辑（状态判断、条件组合）
- 记录涉及的枚举类型

#### Step 2：创建后端 Action

```java
@Getter
@Setter
@Accessors(chain = true)
public class XxxAction implements Action {
    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    // ... 其他权限字段
}
```

#### Step 3：创建后端 ActionChecker

```java
@Component
public class XxxActionChecker extends AbstractActionChecker<XxxEntity, XxxAction> {
    @Override
    protected XxxAction doAuthorize(XxxEntity entity) {
        var action = new XxxAction();
        action.setEdit(Allow.allowWhen(condition, "原因"));
        // ... 设置其他权限
        return action;
    }
}
```

#### Step 4：修改 DTO 定义

```typescript
export interface XxxDto {
  id?: number;
  // ... 其他字段
  $action?: {
    edit: boolean;
    submit: boolean;
    delete: boolean;
    // ... 其他权限
  };
}
```

#### Step 5：修改 Converter

```java
@Mapping(target = "$action", expression = "java(actionManager.authorize(entity))")
XxxDto toDto(XxxEntity entity);
```

#### Step 6：修改前端使用

- 查找所有 `XxxService.canXxx(dto)` 调用
- 替换为 `dto.$action?.xxx ?? false`
- 删除 Service import

#### Step 7：删除前端 Service

- 确认无引用后删除 Service 文件

---

## 四、实施计划

### 4.1 阶段划分

| 阶段 | 内容 | Service 数量 | 预估工作量 |
|------|------|-------------|-----------|
| **阶段一** | 已有 Action 的 Service | 6 | 2 天 |
| **阶段二** | 主数据模块 | 5 | 2 天 |
| **阶段三** | 采购模块 | 8 | 3 天 |
| **阶段四** | 生产模块 | 4 | 2 天 |
| **阶段五** | 样衣模块 | 5 | 2 天 |
| **阶段六** | 库存模块 | 4 | 2 天 |
| **阶段七** | 财务模块 | 5 | 2 天 |
| **阶段八** | 其他模块 | 6 | 2 天 |

### 4.2 阶段一：已有 Action 的 Service（优先）

**目标**：完成已有后端 Action 的前端迁移

| Service | 后端 Action | 前端修改 | 状态 |
|---------|------------|---------|------|
| BulkOrderService.ts | BulkOrderAction | 修改使用 $action | 待开始 |
| BulkShipmentCostService.ts | BulkShipmentCostAction | 修改使用 $action | 待开始 |
| VasBomService.ts | VasBomAction | 已部分使用 $action | 待完成 |
| ProductionScheduleService.ts | ProductionScheduleAction | 修改使用 $action | 待开始 |
| MaterialPurchaseReceiptService.ts | MaterialPurchaseReceiptAction | 修改使用 $action | 待开始 |
| MaterialPurchaseSettlementService.ts | MaterialPurchaseSettlementAction | 修改使用 $action | 待开始 |

**任务清单**：
1. [ ] 分析 BulkOrderService.ts 使用情况
2. [ ] 分析 BulkShipmentCostService.ts 使用情况
3. [ ] 分析 VasBomService.ts 使用情况
4. [ ] 分析 ProductionScheduleService.ts 使用情况
5. [ ] 分析 MaterialPurchaseReceiptService.ts 使用情况
6. [ ] 分析 MaterialPurchaseSettlementService.ts 使用情况
7. [ ] 修改前端使用 $action
8. [ ] 删除 Service 文件

### 4.3 阶段二：主数据模块

**目标**：创建主数据模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| CompanyService.ts | 待分析 | CompanyAction | 待开始 |
| CustomerService.ts | canEdit, canDelete, canSubmit, canEnable, canDisable | CustomerAction | 待开始 |
| FactoryService.ts | 待分析 | FactoryAction | 待开始 |
| SupplierService.ts | 待分析 | SupplierAction | 待开始 |
| ThirdCompanyService.ts | 待分析 | ThirdCompanyAction | 待开始 |

**任务清单**：
1. [ ] 分析 CompanyService.ts
2. [ ] 分析 CustomerService.ts
3. [ ] 分析 FactoryService.ts
4. [ ] 分析 SupplierService.ts
5. [ ] 分析 ThirdCompanyService.ts
6. [ ] 创建后端 Action 和 ActionChecker
7. [ ] 修改 DTO 和 Converter
8. [ ] 修改前端使用
9. [ ] 删除 Service 文件

### 4.4 阶段三：采购模块

**目标**：创建采购模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| MaterialDevOrderService.ts | 待分析 | MaterialDevOrderAction | 待开始 |
| MaterialPurchaseOrderService.ts | canEdit, canDelete, canSubmit, canRevoke | MaterialPurchaseOrderAction | 待开始 |
| MaterialPurchaseScheduleService.ts | 待分析 | MaterialPurchaseScheduleAction | 待开始 |
| MaterialSampleOrderService.ts | 待分析 | MaterialSampleOrderAction | 待开始 |
| MaterialRegisterOrderService.ts | 待分析 | MaterialRegisterOrderAction | 待开始 |
| MaterialService.ts | 待分析 | MaterialAction | 待开始 |
| MaterialTransferScheduleService.ts | 待分析 | MaterialTransferScheduleAction | 待开始 |
| MaterialPurchaseContractAction | - | ✅ 已有 | - |

**任务清单**：
1. [ ] 分析各 Service 权限方法
2. [ ] 创建后端 Action 和 ActionChecker
3. [ ] 修改 DTO 和 Converter
4. [ ] 修改前端使用
5. [ ] 删除 Service 文件

### 4.5 阶段四：生产模块

**目标**：创建生产模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| ProductionScheduleService.ts | canEdit, canDelete | ✅ 已有 | 待迁移 |
| ProductionTransferService.ts | 待分析 | ProductionTransferAction | 待开始 |
| ProductionMaterialReturnService.ts | 待分析 | ProductionMaterialReturnAction | 待开始 |
| ProductionContractAction | - | ✅ 已有 | - |

**任务清单**：
1. [ ] 分析各 Service 权限方法
2. [ ] 创建后端 Action 和 ActionChecker
3. [ ] 修改 DTO 和 Converter
4. [ ] 修改前端使用
5. [ ] 删除 Service 文件

### 4.6 阶段五：样衣模块

**目标**：创建样衣模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| SampleOrderService.ts | 待分析 | SampleOrderAction | 待开始 |
| SampleOrderDeliveryService.ts | 待分析 | SampleOrderDeliveryAction | 待开始 |
| SampleOrderReceiptService.ts | 待分析 | SampleOrderReceiptAction | 待开始 |
| SampleProductionScheduleService.ts | 待分析 | SampleProductionScheduleAction | 待开始 |
| SampleUsageService.ts | 待分析 | SampleUsageAction | 待开始 |

**任务清单**：
1. [ ] 分析各 Service 权限方法
2. [ ] 创建后端 Action 和 ActionChecker
3. [ ] 修改 DTO 和 Converter
4. [ ] 修改前端使用
5. [ ] 删除 Service 文件

### 4.7 阶段六：库存模块

**目标**：创建库存模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| StockCollateOrderService.ts | 待分析 | StockCollateOrderAction | 待开始 |
| StockTransferOrderService.ts | 待分析 | StockTransferOrderAction | 待开始 |
| WarehouseService.ts | 待分析 | WarehouseAction | 待开始 |
| OtherFeeService.ts | 待分析 | OtherFeeAction | 待开始 |

**任务清单**：
1. [ ] 分析各 Service 权限方法
2. [ ] 创建后端 Action 和 ActionChecker
3. [ ] 修改 DTO 和 Converter
4. [ ] 修改前端使用
5. [ ] 删除 Service 文件

### 4.8 阶段七：财务模块

**目标**：创建财务模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| DeliveryBookingService.ts | 多个权限方法 | DeliveryBookingAction | 待开始 |
| DeliveryRequestService.ts | 待分析 | DeliveryRequestAction | 待开始 |
| InvoiceService.ts | 待分析 | InvoiceAction | 待开始 |
| InvoiceMatchRequestService.ts | 待分析 | InvoiceMatchRequestAction | 待开始 |
| LogisticsBillRequestService.ts | 待分析 | LogisticsBillRequestAction | 待开始 |
| PaymentRequestAction | - | ✅ 已有 | - |

**任务清单**：
1. [ ] 分析各 Service 权限方法
2. [ ] 创建后端 Action 和 ActionChecker
3. [ ] 修改 DTO 和 Converter
4. [ ] 修改前端使用
5. [ ] 删除 Service 文件

### 4.9 阶段八：其他模块

**目标**：创建其他模块 Action 并迁移

| Service | 权限方法 | 后端 Action | 状态 |
|---------|---------|------------|------|
| BizDictService.ts | canDelete, canEdit, canSubmit, canEnable, canDisable | BizDictAction | 待开始 |
| BulkBomService.ts | 待分析 | BulkBomAction | 待开始 |
| BulkBudgetService.ts | 待分析 | BulkBudgetAction | 待开始 |
| BulkMaterialService.ts | 待分析 | BulkMaterialAction | 待开始 |
| BulkQuotationService.ts | 待分析 | BulkQuotationAction | 待开始 |
| BulkTechnicService.ts | 待分析 | BulkTechnicAction | 待开始 |
| ClauseService.ts | 待分析 | ClauseAction | 待开始 |
| DingDingService.ts | 待分析 | DingDingAction | 待开始 |
| ForwarderService.ts | 待分析 | ForwarderAction | 待开始 |
| ShipmentService.ts | 待分析 | ShipmentAction | 待开始 |
| StyleService.ts | 待分析 | StyleAction | 待开始 |

**任务清单**：
1. [ ] 分析各 Service 权限方法
2. [ ] 创建后端 Action 和 ActionChecker
3. [ ] 修改 DTO 和 Converter
4. [ ] 修改前端使用
5. [ ] 删除 Service 文件

---

## 五、风险与注意事项

### 5.1 风险点

| 风险 | 影响 | 缓解措施 |
|------|------|---------|
| 权限逻辑遗漏 | 功能异常 | 逐个对比前后端权限逻辑 |
| 前端遗漏修改 | 运行时错误 | 全局搜索 Service 引用 |
| 后端 Action 不完整 | 权限判断错误 | 参考 Service 完整实现 |
| DTO 字段缺失 | 类型错误 | 同步修改 DTO 定义 |

### 5.2 注意事项

1. **优先完成阶段一**：已有后端 Action 的 Service 迁移成本低，可快速验证方案
2. **保持权限一致性**：迁移时确保前后端权限判断逻辑完全一致
3. **渐进式迁移**：每个阶段完成后进行测试，确保功能正常
4. **删除前确认**：删除 Service 前确认无引用
5. **类型安全**：DTO 的 `$action` 字段使用可选类型，前端使用时需要空值检查

---

## 六、验收标准

### 6.1 阶段验收

- [ ] 后端 Action 和 ActionChecker 创建完成
- [ ] DTO 添加 `$action` 字段
- [ ] Converter 添加 `$action` 映射
- [ ] 前端所有引用修改完成
- [ ] 前端 Service 文件删除
- [ ] 功能测试通过

### 6.2 最终验收

- [ ] 所有 Service 文件已删除
- [ ] 所有权限判断使用 `$action` 字段
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 功能测试通过

---

## 七、参考示例

### 7.1 VasBomService 迁移示例

**前端 Service（旧）**：
```typescript
function canEdit(vasBom: VasBomDto) {
  if (vasBom?.$action?.edit !== undefined) return !!vasBom.$action.edit;
  return allTrue([isExisting(vasBom?.id), isStatusEqual(vasBom?.status, VasBomStatus.DRAFT)]);
}
```

**前端使用（新）**：
```typescript
const canEdit = vasBom.$action?.edit ?? false;
```

**后端 Action**：
```java
@Getter
@Setter
@Accessors(chain = true)
public class VasBomAction implements Action {
    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow addItem = Allow.deny();
}
```

**后端 ActionChecker**：
```java
@Component
public class VasBomActionChecker extends AbstractActionChecker<VasBom, VasBomAction> {
    @Override
    protected VasBomAction doAuthorize(VasBom vasBom) {
        boolean isDraft = vasBom.getStatus() == VasBomStatus.DRAFT;
        var action = new VasBomAction();
        action.setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"));
        action.setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"));
        action.setAddItem(Allow.allowWhen(isDraft, "只有草稿状态可添加明细"));
        return action;
    }
}
```

---

## 八、下一步行动

1. **启动阶段一**：从已有后端 Action 的 Service 开始迁移
2. **详细分析**：逐个分析 Service 的权限方法和使用情况
3. **创建任务**：为每个 Service 创建具体的迁移任务