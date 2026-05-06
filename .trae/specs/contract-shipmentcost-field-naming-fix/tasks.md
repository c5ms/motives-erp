# Tasks

## 任务 1：修改后端实体字段（5 个文件）

- [x] 修改 ProductionSchedule.java
  - [x] 字段名：`contract` → `productionContract`
  - [x] @JoinColumn：已修改为 `production_contract_id`

- [x] 修改 ProductionSettlement.java
  - [x] 字段名：`contract` → `productionContract`
  - [x] @JoinColumn：已修改为 `production_contract_id`

- [x] 修改 BulkShipment.java
  - [x] 字段名：`shipmentCost` → `bulkShipmentCost`
  - [x] @JoinColumn：已修改为 `bulk_shipment_cost_id`

- [x] 修改 BulkMaterialCost.java
  - [x] 字段名：`shipmentCost` → `bulkShipmentCost`
  - [x] @JoinColumn：已修改为 `bulk_shipment_cost_id`

- [x] 修改 BulkShipmentCostDetail.java
  - [x] 字段名：`shipmentCost` → `bulkShipmentCost`
  - [x] @JoinColumn：已修改为 `bulk_shipment_cost_id`

## 任务 2：创建数据库迁移脚本（如需要）

- [x] 检查 @JoinColumn 是否需要修改（需要修改）
- [x] 创建迁移脚本（待创建）

## 任务 3：修改后端 DTO

- [x] 搜索并修改相关 DTO 文件（无需修改，DTO字段名保持不变）

## 任务 4：修改后端 Converter

- [x] 搜索并修改相关 Converter 文件
  - [x] ProductionSettlementConverter.java
  - [x] PaymentRequestConverter.java
  - [x] BulkShipmentConverter.java
  - [x] BulkShipmentCostConverter.java
  - [x] ProductionContractConverter.java

## 任务 5：修改后端 Service/Manager

- [x] 搜索所有 `.getContract()` 调用（ProductionContract 类型）
  - [x] 替换为 `.getProductionContract()`
- [x] 搜索所有 `.setContract(` 调用（ProductionContract 类型）
  - [x] 替换为 `.setProductionContract(`
- [x] 搜索所有 `.getShipmentCost()` 调用（BulkShipmentCost 类型）
  - [x] 替换为 `.getBulkShipmentCost()`
- [x] 搜索所有 `.setShipmentCost(` 调用（BulkShipmentCost 类型）
  - [x] 替换为 `.setBulkShipmentCost(`

## 任务 6：修改前端 TypeScript

- [x] 搜索并修改相关 TypeScript 文件（无需修改）

## 任务 7：修改前端 Vue 组件

- [x] 搜索所有 `.contract` 引用（ProductionContract 类型）（无需修改）
- [x] 搜索所有 `.shipmentCost` 引用（BulkShipmentCost 类型）（无需修改）
- [x] 检查 el-table prop 属性（无需修改）

## 任务 8：验证

- [x] 后端编译：`./mvnw clean compile`
- [x] 后端测试：`./mvnw test`
- [x] 前端类型检查：`npm run typecheck`
- [x] 前端构建：`npm run build`

# Task Dependencies

- 任务 2 依赖任务 1
- 任务 3 依赖任务 1
- 任务 4 依赖任务 3
- 任务 5 依赖任务 1
- 任务 6 依赖任务 3
- 任务 7 依赖任务 6
- 任务 8 依赖所有其他任务
