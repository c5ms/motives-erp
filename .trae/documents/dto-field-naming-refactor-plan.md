# DTO字段命名整改计划

## 一、整改概述

**整改目标**: 修复DTO字段命名不规范问题，提高代码可读性和可维护性  
**整改范围**: 10个DTO类的字段命名问题  
**预计工作量**: 6小时  
**整改策略**: 按优先级分三轮进行，每轮整改后验证通过再进行下一轮

## 二、整改原则

1. **安全第一**: 每轮整改后必须运行测试，确保功能正常
2. **影响范围最小化**: 使用GitNexus影响分析工具，确保不遗漏任何引用
3. **前后端同步**: 后端整改完成后，立即更新前端TypeScript DTO
4. **数据库谨慎**: 涉及数据库字段修改的，需要编写迁移脚本

## 三、整改轮次安排

### 第一轮：高优先级问题（命名歧义严重）

**预计时间**: 2小时  
**问题数量**: 3个  
**特点**: 字段名与类型不匹配，容易引起严重歧义

#### 任务1.1: PurchaseScheduleDto.contract → purchaseOrder

**影响分析**:
- 后端文件: PurchaseScheduleDto, PurchaseScheduleConverter, PurchaseScheduleService, PurchaseScheduleManager, PurchaseScheduleRepository
- 前端文件: PurchaseScheduleDto.ts, MaterialScheduler.vue, PurchaseOrderSchedulesStatLine.vue 等
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析 `PurchaseScheduleDto.contract` 的影响范围
2. 修改 PurchaseScheduleDto.java 字段名和Schema描述
3. 修改 PurchaseScheduleConverter.java 映射逻辑
4. 修改所有引用该字段的Service/Manager类
5. 运行后端测试: `./mvnw test`
6. 重新生成前端TypeScript DTO
7. 修改前端所有引用该字段的Vue组件
8. 运行前端类型检查: `npm run typecheck`

#### 任务1.2: ProductionScheduleDto.contract → productionContract

**影响分析**:
- 后端文件: ProductionScheduleDto, ProductionScheduleConverter, ProductionScheduleService, ProductionScheduleManager
- 前端文件: ProductionScheduleDto.ts, ProductionScheduleEdit.vue 等
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析 `ProductionScheduleDto.contract` 的影响范围
2. 修改 ProductionScheduleDto.java 字段名和Schema描述
3. 修改 ProductionScheduleConverter.java 映射逻辑
4. 修改所有引用该字段的Service/Manager类
5. 运行后端测试: `./mvnw test`
6. 重新生成前端TypeScript DTO
7. 修改前端所有引用该字段的Vue组件
8. 运行前端类型检查: `npm run typecheck`

#### 任务1.3: BulkShipmentDto.settlementId → productionSettlementId

**影响分析**:
- 后端文件: BulkShipmentDto, BulkShipmentConverter, BulkShipmentService, BulkShipmentManager
- 前端文件: BulkShipmentDto.ts, BulkShipmentEdit.vue 等
- 数据库: **需要修改** `bulk_shipment` 表的 `settlement_id` 列为 `production_settlement_id`

**整改步骤**:
1. 使用 `gitnexus_impact` 分析 `BulkShipmentDto.settlementId` 的影响范围
2. 编写数据库迁移脚本:
   ```sql
   ALTER TABLE bulk_shipment CHANGE COLUMN settlement_id production_settlement_id BIGINT;
   ```
3. 修改 BulkShipmentDto.java 字段名和Schema描述
4. 修改 BulkShipment 实体类的字段映射
5. 修改 BulkShipmentConverter.java 映射逻辑
6. 修改所有引用该字段的Service/Manager类
7. 运行后端测试: `./mvnw test`
8. 重新生成前端TypeScript DTO
9. 修改前端所有引用该字段的Vue组件
10. 运行前端类型检查: `npm run typecheck`
11. 在测试环境执行数据库迁移脚本

**第一轮验收标准**:
- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 前端构建成功
- [ ] 功能验证通过（采购进度、生产排产、大货出货功能正常）

---

### 第二轮：中优先级问题（字段名不够明确）

**预计时间**: 3小时  
**问题数量**: 6个  
**特点**: settlementId字段命名不明确，需要根据业务上下文明确是哪种结算单

#### 任务2.1: InvoiceMatchRequestItemDto.settlementId → purchaseSettlementId

**影响分析**:
- 后端文件: InvoiceMatchRequestItemDto, InvoiceMatchRequestItemConverter, InvoiceMatchRequestService
- 前端文件: InvoiceMatchRequestItemDto.ts
- 数据库: 无需修改（这是DTO字段，不映射数据库）

**整改步骤**:
1. 使用 `gitnexus_impact` 分析影响范围
2. 修改 InvoiceMatchRequestItemDto.java 字段名和Schema描述
3. 修改所有引用该字段的类
4. 运行后端测试
5. 重新生成前端TypeScript DTO
6. 运行前端类型检查

#### 任务2.2: PurchaseSettlementPickReceiptItemDto.settlementId → purchaseSettlementId

**影响分析**:
- 后端文件: PurchaseSettlementPickReceiptItemDto, 相关Converter和Service
- 前端文件: PurchaseSettlementPickReceiptItemDto.ts
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析影响范围
2. 修改 DTO 字段名和Schema描述
3. 修改所有引用该字段的类
4. 运行后端测试
5. 重新生成前端TypeScript DTO
6. 运行前端类型检查

#### 任务2.3: InvoiceReceiptUsageDetailDto.settlementId → purchaseSettlementId

**影响分析**:
- 后端文件: InvoiceReceiptUsageDetailDto, 相关Converter和Service
- 前端文件: InvoiceReceiptUsageDetailDto.ts
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析影响范围
2. 修改 DTO 字段名和Schema描述
3. 修改所有引用该字段的类
4. 运行后端测试
5. 重新生成前端TypeScript DTO
6. 运行前端类型检查

#### 任务2.4: PurchaseSettlementItemDto.settlementId → purchaseSettlementId

**影响分析**:
- 后端文件: PurchaseSettlementItemDto, 相关Converter和Service
- 前端文件: PurchaseSettlementItemDto.ts
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析影响范围
2. 修改 DTO 字段名和Schema描述
3. 修改所有引用该字段的类
4. 运行后端测试
5. 重新生成前端TypeScript DTO
6. 运行前端类型检查

#### 任务2.5: DeliverySettlementItemDto.settlementId → deliverySettlementId

**影响分析**:
- 后端文件: DeliverySettlementItemDto, 相关Converter和Service
- 前端文件: DeliverySettlementItemDto.ts
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析影响范围
2. 修改 DTO 字段名和Schema描述
3. 修改所有引用该字段的类
4. 运行后端测试
5. 重新生成前端TypeScript DTO
6. 运行前端类型检查

#### 任务2.6: DeliveryBookingSettlementFeeDto.settlementId → deliveryBookingSettlementId

**影响分析**:
- 后端文件: DeliveryBookingSettlementFeeDto, 相关Converter和Service
- 前端文件: DeliveryBookingSettlementFeeDto.ts
- 数据库: 无需修改

**整改步骤**:
1. 使用 `gitnexus_impact` 分析影响范围
2. 修改 DTO 字段名和Schema描述
3. 修改所有引用该字段的类
4. 运行后端测试
5. 重新生成前端TypeScript DTO
6. 运行前端类型检查

**第二轮验收标准**:
- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 前端构建成功
- [ ] 功能验证通过（发票匹配、结算单相关功能正常）

---

### 第三轮：低优先级问题（需要确认业务上下文）

**预计时间**: 1小时  
**问题数量**: 2个  
**特点**: 需要先确认业务上下文，再决定是否整改

#### 任务3.1: 确认 ProductionReportDto.contractId 的业务含义

**待确认问题**:
- 这个 contractId 指的是采购合同还是加工合同？
- 从 ProductionReportDto 的业务场景来看，生产日报应该关联的是加工合同
- 需要与业务人员确认

**确认步骤**:
1. 查看 ProductionReportDto 的使用场景
2. 查看 ProductionReport 实体的关联关系
3. 与业务人员确认该字段的实际含义
4. 如果确认是加工合同，则修改为 `productionContractId`

**可能的整改**:
```java
// 如果确认是加工合同
@Schema(description = "加工合同ID")
private Long productionContractId;
```

#### 任务3.2: 确认 PaymentRequestContractAdvanceGroupDto.contractId 的业务含义

**待确认问题**:
- 这个 contractId 在付款申请的预付款抵扣分组中使用
- 从业务逻辑来看，这个分组可能同时包含采购合同和加工合同
- 需要确认是否需要区分，或者保持通用命名

**确认步骤**:
1. 查看 PaymentRequestContractAdvanceGroupDto 的使用场景
2. 查看该DTO如何被填充数据
3. 确认是否需要区分合同类型
4. 如果需要区分，可能需要重新设计该DTO

**可能的整改方案**:
- 方案1: 保持 `contractId` 不变，因为这是一个通用的合同ID
- 方案2: 如果只用于加工合同，改为 `productionContractId`
- 方案3: 如果只用于采购合同，改为 `purchaseOrderId`

**第三轮验收标准**:
- [ ] 业务上下文已确认
- [ ] 整改方案已确定
- [ ] 如需整改，整改完成并测试通过

---

## 四、风险控制措施

### 4.1 技术风险

| 风险项 | 影响 | 缓解措施 |
|--------|------|---------|
| 遗漏字段引用 | 编译失败或运行时错误 | 使用GitNexus全面扫描影响范围 |
| 前端类型错误 | 前端构建失败 | TypeScript严格模式检查 |
| 数据库迁移失败 | 数据丢失 | 先备份数据库，测试环境验证 |
| 功能回归 | 业务功能异常 | 每轮整改后运行完整测试 |

### 4.2 业务风险

| 风险项 | 影响 | 缓解措施 |
|--------|------|---------|
| API兼容性 | 前端调用失败 | 前后端同步修改 |
| 第三方系统集成 | 集成失败 | 检查是否有外部系统调用 |
| 用户培训 | 用户困惑 | 更新API文档和用户手册 |

### 4.3 回滚方案

每轮整改前:
1. 创建Git分支: `git checkout -b fix/dto-naming-round-{N}`
2. 备份数据库（涉及数据库修改时）
3. 记录当前版本号

如果整改失败:
1. 回滚代码: `git checkout main`
2. 回滚数据库: 执行回滚脚本
3. 重新部署旧版本

---

## 五、执行时间表

| 轮次 | 开始时间 | 预计完成 | 负责人 | 状态 |
|------|---------|---------|--------|------|
| 第一轮 | 待定 | +2小时 | 开发团队 | 待开始 |
| 第二轮 | 待定 | +3小时 | 开发团队 | 待开始 |
| 第三轮 | 待定 | +1小时 | 开发团队 | 待开始 |

**总计**: 6小时

---

## 六、验收清单

### 整改完成标准

- [ ] 所有10个问题字段已整改或确认不需要整改
- [ ] 后端编译通过: `./mvnw clean compile`
- [ ] 后端测试通过: `./mvnw test`
- [ ] 前端类型检查通过: `npm run typecheck`
- [ ] 前端构建成功: `npm run build`
- [ ] 功能验证通过: 所有相关业务功能正常
- [ ] API文档已更新
- [ ] 代码已合并到主分支

### 文档更新

- [ ] 更新检查报告: 标记已整改的问题
- [ ] 更新API文档: 反映字段名变更
- [ ] 更新开发规范: 添加DTO命名规范检查机制

---

## 七、后续改进建议

### 7.1 建立命名规范检查机制

1. **代码审查清单**: 在PR审查时检查DTO字段命名
2. **静态代码分析**: 使用工具自动检测命名不规范问题
3. **开发规范培训**: 对开发团队进行命名规范培训

### 7.2 防止新增问题

1. **DTO命名规范文档**: 明确命名规则和示例
2. **代码模板**: 提供标准的DTO代码模板
3. **自动化检查**: 在CI/CD流程中加入命名规范检查

---

## 八、附录

### 8.1 相关文档

- [DTO字段命名全面检查报告](./dto-field-naming-full-inspection-report.md)
- [实体字段命名全面规范化计划](./entity-field-naming-standardization-plan.md)
- [ERP开发规范](../AGENTS.md)

### 8.2 工具使用

**GitNexus影响分析**:
```bash
# 分析字段影响范围
gitnexus_impact({target: "PurchaseScheduleDto.contract", direction: "upstream"})

# 检测未提交的变更
gitnexus_detect_changes()
```

**后端测试**:
```bash
cd motives-erp-service
./mvnw test
```

**前端类型检查**:
```bash
cd motives-erp-ui
npm run typecheck
```

**前端构建**:
```bash
cd motives-erp-ui
npm run build
```
