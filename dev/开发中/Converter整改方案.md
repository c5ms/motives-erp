# Converter 整改方案

## 一、现状分析

| 问题类型 | 数量 | 风险等级 |
|---------|------|---------|
| Converter依赖Converter | 8个 | 🔴 高（违反架构测试） |
| 代码重复（补平外键/映射VO） | 普遍 | 🟡 中（维护成本高） |

### 涉及文件清单

| 序号 | 文件 | 依赖的Converter | 状态 |
|-----|------|----------------|------|
| 1 | `PaymentRequestConverter.java` | MaterialPurchaseSettlementConverter, ProductionSettlementConverter, DeliveryBookingSettlementConverter, LogisticsBillRequestConverter | ✅ 已完成 |
| 2 | `ProductionSettlementConverter.java` | BulkShipmentConverter, ProductionSettlementFeeConverter | ✅ 已完成 |
| 3 | `MaterialPurchaseSettlementConverter.java` | MaterialPurchaseReceiptItemConverter, MaterialPurchaseSettlementFeeConverter, MaterialPurchaseContractFeeConverter | ✅ 已完成 |
| 4 | `DeliveryBookingSettlementConverter.java` | DeliveryBookingSettlementFeeConverter | ✅ 已完成 |
| 5 | `InvoiceMatchRequestConverter.java` | InvoiceConverter, MaterialPurchaseReceiptItemConverter | ✅ 已完成 |
| 6 | `MaterialPurchaseReceiptConverter.java` | MaterialPurchaseReceiptItemConverter | ✅ 已完成 |
| 7 | `ProductionScheduleConverter.java` | ProductionContractConverter | ✅ 已完成 |
| 8 | `StockCollateOrderConverter.java` | StockConverter | ✅ 已完成 |

### 依赖关系图

```
PaymentRequestConverter
├── MaterialPurchaseSettlementConverter
│   ├── MaterialPurchaseReceiptItemConverter
│   ├── MaterialPurchaseSettlementFeeConverter
│   └── MaterialPurchaseContractFeeConverter
├── ProductionSettlementConverter
│   ├── BulkShipmentConverter
│   └── ProductionSettlementFeeConverter
├── DeliveryBookingSettlementConverter
│   └── DeliveryBookingSettlementFeeConverter
└── LogisticsBillRequestConverter

InvoiceMatchRequestConverter
├── InvoiceConverter
└── MaterialPurchaseReceiptItemConverter

MaterialPurchaseReceiptConverter
└── MaterialPurchaseReceiptItemConverter

ProductionScheduleConverter
└── ProductionContractConverter

StockCollateOrderConverter
└── StockConverter
```

---

## 二、整改目标

| 目标 | 说明 | 状态 |
|------|------|------|
| 消除Converter循环依赖 | 所有Converter不得依赖其他Converter | ✅ 已完成 |
| 统一转换模式 | 标准化`toQueryResult`/`toDto`实现 | 待执行 |
| 明确职责边界 | Converter只做数据转换，不做业务逻辑 | 待执行 |

---

## 三、详细步骤清单

### 阶段一：消除Converter循环依赖（P0） ✅ 已完成

#### 步骤1：分析依赖关系

- [x] 1.1 使用 `grep` 确认8个文件的具体Converter依赖
- [x] 1.2 绘制依赖关系图，确认是否有交叉依赖
- [x] 1.3 确定拆分优先级（从叶子节点开始）

#### 步骤2：拆分 StockCollateOrderConverter

- [x] 2.1 分析依赖的 `StockConverter` 方法
- [x] 2.2 将 `toDto` 方法内联为 `toStockDto`
- [x] 2.3 移除对 `StockConverter` 的依赖注入
- [x] 2.4 运行架构测试验证

#### 步骤3：拆分 ProductionScheduleConverter

- [x] 3.1 分析依赖的 `ProductionContractConverter` 方法
- [x] 3.2 移除对 `ProductionContractConverter` 的依赖注入
- [x] 3.3 运行架构测试验证

#### 步骤4：拆分 MaterialPurchaseReceiptConverter

- [x] 4.1 分析依赖的 `MaterialPurchaseReceiptItemConverter` 方法
- [x] 4.2 将 `toDto` 方法内联为 `toItemDto`
- [x] 4.3 移除依赖注入
- [x] 4.4 运行测试验证

#### 步骤5：拆分 DeliveryBookingSettlementConverter

- [x] 5.1 分析依赖的 `DeliveryBookingSettlementFeeConverter` 方法
- [x] 5.2 将 `toDto` 方法内联为 `toFeeDto`
- [x] 5.3 移除依赖注入
- [x] 5.4 运行测试验证

#### 步骤6：拆分 InvoiceMatchRequestConverter

- [x] 6.1 分析依赖的 `InvoiceConverter`、`MaterialPurchaseReceiptItemConverter` 方法
- [x] 6.2 将 `toInvoiceDto`、`toReceiptItemDto` 方法内联
- [x] 6.3 移除依赖注入
- [x] 6.4 运行测试验证

#### 步骤7：拆分 MaterialPurchaseSettlementConverter

- [x] 7.1 分析依赖的Converter方法
- [x] 7.2 内联 `toSettlementFeeDto`、`toContractFeeDto`、`toReceiptItemDto` 方法
- [x] 7.3 移除依赖注入
- [x] 7.4 运行测试验证

#### 步骤8：拆分 ProductionSettlementConverter

- [x] 8.1 分析依赖的 `BulkShipmentConverter`、`ProductionSettlementFeeConverter` 方法
- [x] 8.2 内联 `toShipmentDto`、`toSettlementFeeDto` 方法
- [x] 8.3 移除依赖注入
- [x] 8.4 运行测试验证

#### 步骤9：拆分 PaymentRequestConverter

- [x] 9.1 分析依赖的4个Converter方法
- [x] 9.2 内联 `toMaterialSettlementDto`、`toProductionSettlementDto`、`toDeliveryBookingSettlementDto` 方法
- [x] 9.3 移除依赖注入
- [x] 9.4 运行测试验证

#### 步骤10：阶段验收

- [x] 10.1 运行架构测试 `ApplicationArchitectureTest` - **通过**
- [x] 10.2 确认无循环依赖 - **通过**
- [x] 10.3 Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

---

### 阶段二：统一转换模式（P1）

#### 步骤11：制定转换模式规范

- [ ] 11.1 定义 `toQueryResult` 标准实现模板
- [ ] 11.2 定义 `toDto` 标准实现模板
- [ ] 11.3 定义外键补平标准写法
- [ ] 11.4 定义VO映射标准写法

#### 步骤12：审查现有Converter

- [ ] 12.1 统计所有Converter文件数量
- [ ] 12.2 分类：简单Converter vs 复杂Converter
- [ ] 12.3 识别不符合规范的Converter

#### 步骤13：重构简单Converter

- [ ] 13.1 按模板重构无子实体的Converter
- [ ] 13.2 统一使用 `BeanUtil.copyProperties` 或 `ModelMapper`
- [ ] 13.3 运行测试验证

#### 步骤14：重构复杂Converter

- [ ] 14.1 重构有子实体列表的Converter
- [ ] 14.2 确保 `toQueryResult` 排除大集合
- [ ] 14.3 确保 `toDto` 包含完整结构
- [ ] 14.4 运行测试验证

#### 步骤15：阶段验收

- [ ] 15.1 代码审查确认规范一致性
- [ ] 15.2 运行全部测试

---

### 阶段三：提取通用工具方法（P2）

#### 步骤16：识别重复代码模式

- [ ] 16.1 统计外键补平代码重复次数
- [ ] 16.2 统计VO映射代码重复次数
- [ ] 16.3 识别可提取的通用逻辑

#### 步骤17：创建 ConverterHelper

- [ ] 17.1 设计 `ConverterHelper` 工具类
- [ ] 17.2 实现 `extractId()` 方法（从关联对象提取ID）
- [ ] 17.3 实现 `mapToVo()` 方法（实体转VO）
- [ ] 17.4 实现 `mapList()` 方法（列表转换）

#### 步骤18：重构Converter使用工具类

- [ ] 18.1 选择1-2个Converter试点重构
- [ ] 18.2 验证工具类可用性
- [ ] 18.3 批量重构其他Converter
- [ ] 18.4 运行测试验证

#### 步骤19：阶段验收

- [ ] 19.1 确认代码重复率降低
- [ ] 19.2 运行全部测试
- [ ] 19.3 更新 `doc/backend/converter.md` 文档

---

## 四、验收标准

### 最终验收

- [x] 架构测试 `converter_should_not_access_converter` 通过
- [x] 所有Converter无循环依赖
- [ ] 转换方法命名统一（`toQueryResult`/`toDto`）
- [ ] 外键补平方式统一（使用 `Optional`）
- [ ] 代码注释清晰标注用途
- [ ] 全部单元测试通过

---

## 五、风险与注意事项

| 风险 | 影响 | 缓解措施 |
|------|------|---------|
| 内联代码导致重复 | 维护成本增加 | 阶段三提取工具类解决 |
| 重构影响现有功能 | 功能回归 | 每步运行测试验证 |
| 依赖关系复杂 | 拆分困难 | 从叶子节点开始，逐步推进 |

---

## 六、执行记录

| 日期 | 完成步骤 | 执行人 | 备注 |
|------|---------|--------|------|
| 2026-04-13 | 步骤1-10 | AI | 阶段一完成，架构测试通过 |
