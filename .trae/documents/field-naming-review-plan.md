# 字段命名规范化审查计划

## 审查目标

对三轮字段命名规范化的结果进行全面审查，确保：
1. **领域实体字段合理性**：字段名无歧义，能明确表达业务含义
2. **数据库字段清晰对应**：@JoinColumn 与字段名一致
3. **领域实体与DTO对应**：字段名保持一致
4. **DTO与前端UI对应**：前后端字段名一致
5. **前端使用正确性**：el-table的prop属性正确

## 审查范围

根据GitNexus查询结果，需要审查的实体清单（共12个）：

| 序号 | 实体名 | 文件路径 |
|------|--------|----------|
| 1 | BulkMaterialCost | motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/cost/BulkMaterialCost.java |
| 2 | BulkShipment | motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/shipment/BulkShipment.java |
| 3 | BulkShipmentCostDetail | motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/cost/BulkShipmentCostDetail.java |
| 4 | MaterialRegisterOrderItem | motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/manage/MaterialRegisterOrderItem.java |
| 5 | MaterialRequestItem | motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/request/MaterialRequestItem.java |
| 6 | PaymentRequest | motives-erp-service/src/main/java/com/motiveschina/erp/domain/financial/payment/PaymentRequest.java |
| 7 | ProductionMaterialRequestItem | motives-erp-service/src/main/java/com/motiveschina/erp/domain/production/material/ProductionMaterialRequestItem.java |
| 8 | ProductionSchedule | motives-erp-service/src/main/java/com/motiveschina/erp/domain/production/schedule/ProductionSchedule.java |
| 9 | ProductionSettlement | motives-erp-service/src/main/java/com/motiveschina/erp/domain/financial/settlement/ProductionSettlement.java |
| 10 | PurchaseOrder | motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/purchase/PurchaseOrder.java |
| 11 | PurchaseOrderEntry | motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/purchase/PurchaseOrderEntry.java |
| 12 | PurchaseSettlement | motives-erp-service/src/main/java/com/motiveschina/erp/domain/financial/settlement/PurchaseSettlement.java |

## 审查步骤

### 第一步：检查领域实体的字段都合理，没有歧义，数据库字段都清晰，对应

对每个实体执行以下检查：

1. **读取实体文件**
   - 使用 Read 工具读取实体文件内容

2. **检查字段命名合理性**
   - 字段名是否语义清晰，能明确表达业务含义
   - 字段名是否有歧义（如 contract、plan、request 等过于通用的名称）
   - 字段名是否符合命名规范（使用完整类型名）

3. **检查数据库字段对应**
   - @JoinColumn 的 name 属性是否与字段名一致
   - 外键列名是否清晰（如 production_contract_id 而非 contract_id）

4. **记录问题**
   - 记录发现的字段命名问题
   - 记录数据库列名不一致的问题

### 第二步：检查领域实体与Dto对应

对每个实体执行以下检查：

1. **查找对应的DTO文件**
   - 使用 Glob 查找对应的 DTO 文件（如 ProductionSettlementDto.java）

2. **读取DTO文件**
   - 使用 Read 工具读取 DTO 文件内容

3. **检查字段对应关系**
   - 实体的字段名是否与 DTO 的字段名一致
   - 特别关注关联实体的ID字段（如 productionContractId）
   - 特别关注关联实体的对象字段（如 productionContract）

4. **记录问题**
   - 记录字段名不一致的问题
   - 记录缺失的字段

### 第三步：检查Dto与前端ui的dto对应

对每个实体执行以下检查：

1. **查找对应的前端TypeScript文件**
   - 使用 Glob 查找对应的 TypeScript 文件（如 ProductionSettlementDto.ts）

2. **读取TypeScript文件**
   - 使用 Read 工具读取 TypeScript 文件内容

3. **检查字段对应关系**
   - 后端 DTO 的字段名是否与前端 TypeScript 的字段名一致
   - 特别关注关联实体的ID字段
   - 特别关注关联实体的对象字段

4. **记录问题**
   - 记录字段名不一致的问题
   - 记录缺失的字段

### 第四步：检查前端使用到dto的地方都正确，el-table的prop也正确

对每个实体执行以下检查：

1. **查找使用该DTO的Vue组件**
   - 使用 Grep 搜索引用该 DTO 的 Vue 文件

2. **检查el-table的prop属性**
   - 使用 Grep 搜索 el-table 的 prop 属性
   - 检查 prop 属性值是否与 DTO 字段名一致

3. **检查其他使用DTO的地方**
   - 检查表单绑定（v-model）
   - 检查数据显示（{{ }}）
   - 检查方法调用

4. **记录问题**
   - 记录 prop 属性不正确的问题
   - 记录其他使用不正确的问题

## 执行计划

### 阶段一：逐个实体审查（12个实体）

按照实体清单顺序，逐个执行四个步骤的审查：

1. **BulkMaterialCost**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

2. **BulkShipment**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

3. **BulkShipmentCostDetail**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

4. **MaterialRegisterOrderItem**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

5. **MaterialRequestItem**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

6. **PaymentRequest**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

7. **ProductionMaterialRequestItem**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

8. **ProductionSchedule**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

9. **ProductionSettlement**
   - [ ] 第一步：检查实体字段
   - [ ] 第二步：检查实体与DTO对应
   - [ ] 第三步：检查DTO与前端对应
   - [ ] 第四步：检查前端使用

10. **PurchaseOrder**
    - [ ] 第一步：检查实体字段
    - [ ] 第二步：检查实体与DTO对应
    - [ ] 第三步：检查DTO与前端对应
    - [ ] 第四步：检查前端使用

11. **PurchaseOrderEntry**
    - [ ] 第一步：检查实体字段
    - [ ] 第二步：检查实体与DTO对应
    - [ ] 第三步：检查DTO与前端对应
    - [ ] 第四步：检查前端使用

12. **PurchaseSettlement**
    - [ ] 第一步：检查实体字段
    - [ ] 第二步：检查实体与DTO对应
    - [ ] 第三步：检查DTO与前端对应
    - [ ] 第四步：检查前端使用

### 阶段二：问题汇总与修复

1. **汇总所有发现的问题**
   - 按实体分类汇总问题
   - 按问题类型分类（字段命名、DTO对应、前端使用）

2. **制定修复方案**
   - 确定修复优先级
   - 制定具体的修复步骤

3. **执行修复**
   - 逐个修复发现的问题
   - 确保修复后编译通过

4. **验证修复结果**
   - 后端编译验证
   - 前端类型检查验证
   - 测试验证

## 审查工具

- **GitNexus**：列出实体清单，避免遗漏
- **Read**：读取文件内容
- **Grep**：搜索字段引用和使用情况
- **Glob**：查找相关文件
- **SearchReplace**：修复发现的问题

## 预期成果

1. **审查报告**：详细记录每个实体的审查结果
2. **问题清单**：列出所有发现的问题
3. **修复方案**：针对每个问题的具体修复步骤
4. **验证结果**：修复后的编译和测试结果

## 注意事项

1. **避免遗漏**：严格按照实体清单逐个审查
2. **详细记录**：每个问题都要记录具体位置和原因
3. **系统性检查**：按照四个步骤系统性地检查每个实体
4. **验证修复**：每次修复后都要验证编译和测试通过
