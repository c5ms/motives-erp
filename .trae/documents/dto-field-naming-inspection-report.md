# DTO字段命名规范性检查报告

## 一、检查概述

**检查时间**: 2026-05-03  
**检查范围**: motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto 目录下的所有 DTO 类  
**检查标准**: 参考《实体字段命名全面规范化计划》  
**DTO总数**: 152个

## 二、检查标准

**核心规则**: 所有实体引用字段使用完整类型名（去掉重复前缀）

**示例**:
```java
// ✅ 正确
class PurchaseScheduleDto {
    private PurchaseOrderVo purchaseOrder;  // 明确：采购单
    private SupplierVo supplier;            // 明确：供应商
}

// ❌ 错误
class PurchaseScheduleDto {
    private PurchaseOrderVo contract;       // 不明确：合同？采购单？
    private SupplierVo supplier;            // 正确
}
```

## 三、问题汇总

### 3.1 高优先级问题（命名歧义严重）

| DTO类名 | 当前字段名 | 字段类型 | 期望字段名 | 问题描述 | 影响范围 |
|---------|-----------|---------|-----------|---------|---------|
| **PurchaseScheduleDto** | `contract` | PurchaseOrderVo | `purchaseOrder` | 字段名与类型不匹配，类型是采购单，字段名却是合同 | 约20+文件 |
| **ProductionScheduleDto** | `contract` | ProductionContractVo | `productionContract` | 字段名过于通用，不明确是哪种合同 | 约15+文件 |
| **BulkShipmentDto** | `settlementId` | Long | `productionSettlementId` | 字段名不明确，无法区分是采购结算还是加工结算 | 约10+文件 |

### 3.2 中优先级问题（命名不够明确）

| DTO类名 | 当前字段名 | 字段类型 | 期望字段名 | 问题描述 | 影响范围 |
|---------|-----------|---------|-----------|---------|---------|
| MaterialRequestItemDto | `bulkOrderItem` | BulkOrderItemVo | ✅ 已正确 | - | - |
| MaterialBatchDto | - | - | - | 未发现命名问题 | - |
| MaterialReceiptDto | - | - | - | 未发现命名问题 | - |

### 3.3 已正确命名的DTO（作为参考）

| DTO类名 | 字段名 | 字段类型 | 说明 |
|---------|-------|---------|------|
| **BulkMaterialCostDto** | `purchaseSettlement` | PurchaseSettlementVo | ✅ 正确：明确是采购结算单 |
| **BulkMaterialCostDto** | `purchaseOrder` | PurchaseOrderVo | ✅ 正确：明确是采购单 |
| **BulkMaterialCostDto** | `bulkShipment` | BulkShipmentVo | ✅ 正确：明确是大货出货单 |
| **ProductionSettlementDto** | `productionContract` | ProductionContractVo | ✅ 正确：明确是加工合同 |
| **PurchaseSettlementFeeDto** | `purchaseSettlementId` | Long | ✅ 正确：明确是采购结算单ID |
| **ProductionSettlementFeeDto** | `productionSettlementId` | Long | ✅ 正确：明确是加工结算单ID |

## 四、详细问题分析

### 4.1 PurchaseScheduleDto#contract 问题

**当前代码**:
```java
@Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
private PurchaseOrderVo contract;
```

**问题分析**:
- 字段类型是 `PurchaseOrderVo`（采购单）
- 字段名却是 `contract`（合同）
- Schema description 是"合同信息"
- 这导致代码可读性差，容易引起歧义

**整改方案**:
```java
@Schema(description = "采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
private PurchaseOrderVo purchaseOrder;
```

**影响范围**:
- 后端: PurchaseScheduleDto, PurchaseScheduleConverter, PurchaseScheduleService, PurchaseScheduleManager 等
- 前端: PurchaseScheduleDto.ts, MaterialScheduler.vue, PurchaseOrderSchedulesStatLine.vue 等
- 数据库: 无需修改（字段名与数据库列名无关）

### 4.2 ProductionScheduleDto#contract 问题

**当前代码**:
```java
@Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
private ProductionContractVo contract;
```

**问题分析**:
- 字段类型是 `ProductionContractVo`（加工合同）
- 字段名是 `contract`（合同），过于通用
- 无法从字段名直接判断是采购合同还是加工合同

**整改方案**:
```java
@Schema(description = "加工合同信息", accessMode = Schema.AccessMode.READ_ONLY)
private ProductionContractVo productionContract;
```

**影响范围**:
- 后端: ProductionScheduleDto, ProductionScheduleConverter, ProductionScheduleService 等
- 前端: ProductionScheduleDto.ts, ProductionScheduleEdit.vue 等
- 数据库: 无需修改

### 4.3 BulkShipmentDto#settlementId 问题

**当前代码**:
```java
@Schema(description = "结算单ID")
private Long settlementId;
```

**问题分析**:
- 字段名是 `settlementId`，不明确是哪种结算单
- 根据业务上下文，应该是加工费结算单
- 与 `PurchaseSettlementDto` 和 `ProductionSettlementDto` 容易混淆

**整改方案**:
```java
@Schema(description = "加工费结算单ID")
private Long productionSettlementId;
```

**影响范围**:
- 后端: BulkShipmentDto, BulkShipmentConverter, BulkShipmentService 等
- 前端: BulkShipmentDto.ts, BulkShipmentEdit.vue 等
- 数据库: 需要修改列名 `settlement_id` → `production_settlement_id`

## 五、整改优先级

### 第一轮：高优先级（命名歧义严重）

**工作量**: 约2小时

| 序号 | DTO类名 | 字段整改 | 预计影响文件数 |
|------|---------|---------|--------------|
| 1 | PurchaseScheduleDto | `contract` → `purchaseOrder` | 20+ |
| 2 | ProductionScheduleDto | `contract` → `productionContract` | 15+ |
| 3 | BulkShipmentDto | `settlementId` → `productionSettlementId` | 10+ |

### 第二轮：中优先级（检查其他DTO）

**工作量**: 约3小时

需要逐个检查剩余的149个DTO文件，确保所有字段命名符合规范。

## 六、整改建议

### 6.1 整改流程

```
1. 创建整改计划文档
   ├── 详细列出所有需要整改的字段
   ├── 评估影响范围
   └── 制定回滚方案

2. 后端整改
   ├── 修改 DTO 字段名
   ├── 修改 Converter 映射
   ├── 修改 Service/Manager 引用
   └── 运行后端测试

3. 前端整改
   ├── 重新生成 TypeScript DTO
   ├── 修改 Vue 组件引用
   └── 运行前端类型检查

4. 数据库整改（如需要）
   ├── 编写迁移脚本
   ├── 测试环境验证
   └── 生产环境执行

5. 验证
   ├── 后端编译测试通过
   ├── 前端类型检查通过
   └── 功能验证通过
```

### 6.2 风险控制

| 风险项 | 缓解措施 |
|--------|---------|
| 遗漏某些使用旧字段名的地方 | 使用 GitNexus 影响分析工具全面扫描 |
| 前端类型错误 | TypeScript 严格模式检查 |
| 功能回归 | 每轮整改后运行完整测试 |
| 数据库迁移失败 | 先备份数据库，测试环境验证 |

### 6.3 验收标准

每轮整改完成后，需满足：

- [ ] 所有 DTO 字段名符合规范
- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 前端构建成功
- [ ] 功能验证通过

## 七、总结

### 7.1 当前状态

- **DTO总数**: 152个
- **发现问题**: 3个高优先级问题
- **影响范围**: 约45+文件
- **预计工作量**: 5小时

### 7.2 下一步行动

1. **立即执行**: 修复3个高优先级问题（PurchaseScheduleDto, ProductionScheduleDto, BulkShipmentDto）
2. **后续执行**: 全面检查剩余149个DTO文件
3. **长期维护**: 建立DTO命名规范检查机制，防止新增问题

### 7.3 参考文档

- 《实体字段命名全面规范化计划》: `.trae/documents/entity-field-naming-standardization-plan.md`
- 《ERP开发规范》: `AGENTS.md`
