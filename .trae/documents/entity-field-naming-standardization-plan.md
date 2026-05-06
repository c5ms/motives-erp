# 实体字段命名全面规范化计划

## 一、整改目标

解决所有实体字段命名不一致问题，建立统一的命名规范：
- **明确性**：字段名应明确表达类型
- **一致性**：整个项目遵循统一规范
- **可扩展性**：便于未来新增类型
- **可读性**：代码即文档，无需查定义

## 二、命名规范

**规则**：所有实体引用字段使用完整类型名（去掉重复前缀）

**示例**：
```java
// ✅ 正确
class BulkMaterialCost {
    private PurchaseSettlement purchaseSettlement;
    private PurchaseOrder purchaseOrder;
    private BulkShipment bulkShipment;
}

// ❌ 错误
class BulkMaterialCost {
    private PurchaseSettlement settlement;  // 不明确
    private PurchaseOrder order;            // 不一致
    private BulkShipment shipment;          // 不一致
}
```

## 三、三轮整改方案

### 第一轮：高优先级字段（settlement 相关）

**目标**：解决 settlement 字段歧义问题

**影响范围**：
- 6 个实体字段
- 约 70+ 个文件

**字段清单**：

| 实体 | 当前字段 | 目标字段 | 类型 |
|------|---------|---------|------|
| BulkMaterialCost | `settlement` | `purchaseSettlement` | PurchaseSettlement |
| MaterialBatch | `settlement` | `purchaseSettlement` | PurchaseSettlement |
| MaterialInboundLedger | `settlement` | `purchaseSettlement` | PurchaseSettlement |
| MaterialReceipt | `settlement` | `purchaseSettlement` | PurchaseSettlement |
| PurchaseSettlementFee | `settlement` | `purchaseSettlement` | PurchaseSettlement |
| ProductionSettlementFee | `settlement` | `productionSettlement` | ProductionSettlement |

**预计工作量**：3 小时

---

### 第二轮：中优先级字段（contract, shipmentCost 等）

**目标**：解决 contract 和 shipmentCost 字段不一致问题

**影响范围**：
- 5 个实体字段
- 约 50+ 个文件

**字段清单**：

| 实体 | 当前字段 | 目标字段 | 类型 |
|------|---------|---------|------|
| ProductionSchedule | `contract` | `productionContract` | ProductionContract |
| ProductionSettlement | `contract` | `productionContract` | ProductionContract |
| BulkShipment | `shipmentCost` | `bulkShipmentCost` | BulkShipmentCost |
| BulkMaterialCost | `shipmentCost` | `bulkShipmentCost` | BulkShipmentCost |
| BulkShipmentCostDetail | `shipmentCost` | `bulkShipmentCost` | BulkShipmentCost |

**预计工作量**：2.5 小时

---

### 第三轮：低优先级字段（order, plan, request 等）

**目标**：解决其他过于通用的字段名问题

**影响范围**：
- 3 个实体字段
- 约 30+ 个文件

**字段清单**：

| 实体 | 当前字段 | 目标字段 | 类型 |
|------|---------|---------|------|
| MaterialRegisterOrderItem | `order` | `materialRegisterOrder` | MaterialRegisterOrder |
| MaterialRequestItem | `plan` | `materialRequest` | MaterialRequest |
| ProductionMaterialRequestItem | `request` | `productionMaterialRequest` | ProductionMaterialRequest |

**预计工作量**：1.5 小时

## 四、实施流程

每轮整改遵循相同的流程：

```
1. 创建 spec 文档
   ├── spec.md（详细规范）
   ├── tasks.md（任务清单）
   └── checklist.md（检查清单）

2. 后端修改
   ├── 实体字段修改
   ├── 数据库迁移脚本
   ├── DTO 修改
   ├── Converter 修改
   └── Service/Manager 修改

3. 前端修改
   ├── TypeScript 类型定义
   └── Vue 组件

4. 验证
   ├── 后端编译测试
   ├── 前端类型检查
   └── 功能验证
```

## 五、总体工作量

| 轮次 | 实体字段 | 文件数 | 工作量 |
|------|---------|-------|--------|
| 第一轮 | 6 个 | 70+ | 3 小时 |
| 第二轮 | 5 个 | 50+ | 2.5 小时 |
| 第三轮 | 3 个 | 30+ | 1.5 小时 |
| **总计** | **14 个** | **150+** | **7 小时** |

## 六、风险控制

| 风险项 | 缓解措施 |
|--------|---------|
| 遗漏某些使用旧字段名的地方 | 使用 GitNexus 影响分析工具 |
| 数据库迁移失败 | 先备份数据库，测试环境验证 |
| 前端类型错误 | TypeScript 严格模式检查 |
| 功能回归 | 每轮整改后运行完整测试 |

## 七、执行顺序

1. ✅ 创建总体计划（本文档）
2. ✅ 执行第一轮整改（settlement 相关）
3. ✅ 执行第二轮整改（contract, shipmentCost 相关）
4. ✅ 执行第三轮整改（order, plan, request 相关）

## 八、验收标准

每轮整改完成后，需满足：

- [x] 所有实体字段名符合规范
- [x] 所有 DTO 字段名与实体一致
- [x] 所有数据库列名与字段名一致
- [x] 后端编译通过
- [x] 后端测试通过
- [x] 前端类型检查通过
- [x] 前端构建成功
- [x] 功能验证通过
