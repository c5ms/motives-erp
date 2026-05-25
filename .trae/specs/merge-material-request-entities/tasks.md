# Tasks

## Phase 1: 实体改造

- [x] Task 1: 修改 MaterialRequest 实体，新增生产维度字段
  - [x] SubTask 1.1: 新增 productionSchedule 字段（关联排产）
  - [x] SubTask 1.2: 新增 factory 字段（工厂）
  - [x] SubTask 1.3: 新增 productionDemandQty 字段（生产需求量）
  - [x] SubTask 1.4: 新增 purchaseDemandQty 字段（采购分发需求量）
  - [x] SubTask 1.5: 新增 receivedQty 字段（已发料数量）
  - [x] SubTask 1.6: 新增核料相关字段（actualRemainQty, actualConsumeQty 等）

- [x] Task 2: 修改 MaterialRequestItem 实体，新增生产维度字段
  - [x] SubTask 2.1: 新增 productionDemandQty 字段
  - [x] SubTask 2.2: 新增 productionConsumption 字段（生产单耗）
  - [x] SubTask 2.3: 新增 productionScheduleItem 字段（关联排表明细）

## Phase 2: 计算逻辑调整

- [x] Task 3: 修改 MaterialCalculator，合并计算逻辑
  - [x] SubTask 3.1: 修改 calculatePurchaseDemand 方法，同时计算采购和生产需求
  - [x] SubTask 3.2: 新增排产确认时更新 MaterialRequest 的逻辑
  - [x] SubTask 3.3: 删除 calculateProductionDemand 相关方法

- [x] Task 4: 修改 BulkBomService，调整物料需求计算调用
  - [x] SubTask 4.1: BOM 生效时创建 MaterialRequest（包含采购需求）
  - [x] SubTask 4.2: 排产确认时更新 MaterialRequest（填充生产需求）

## Phase 3: 业务逻辑调整

- [x] Task 5: 修改 MaterialReceiptService，调整收料关联逻辑
  - [x] SubTask 5.1: 修改 listAvailableProductionMaterialRequests 方法，直接通过 bulkOrder 查询
  - [x] SubTask 5.2: 修改 addBatch 方法，关联 MaterialRequest 而非 ProductionMaterialRequest

- [x] Task 6: 修改 ProductionManager，调整发料逻辑
  - [x] SubTask 6.1: 修改 syncMaterialRequestReceivedQty 方法
  - [x] SubTask 6.2: 调整核料相关逻辑

- [x] Task 7: 修改 MaterialBatch 实体，调整关联
  - [x] SubTask 7.1: 将 productionMaterialRequest 改为 materialRequest
  - [x] SubTask 7.2: 更新相关查询和业务逻辑

## Phase 4: 数据迁移

- [x] Task 8: 编写数据库迁移脚本
  - [x] SubTask 8.1: MaterialRequest 表新增字段
  - [x] SubTask 8.2: MaterialRequestItem 表新增字段
  - [x] SubTask 8.3: 迁移 ProductionMaterialRequest 数据到 MaterialRequest
  - [x] SubTask 8.4: 迁移 ProductionMaterialRequestItem 数据到 MaterialRequestItem
  - [x] SubTask 8.5: 更新 MaterialBatch 的关联字段
  - [x] SubTask 8.6: 删除 ProductionMaterialRequest 和 ProductionMaterialRequestItem 表

## Phase 5: 清理代码

- [x] Task 9: 删除 ProductionMaterialRequest 相关代码
  - [x] SubTask 9.1: 删除 ProductionMaterialRequest 实体
  - [x] SubTask 9.2: 删除 ProductionMaterialRequestItem 实体
  - [x] SubTask 9.3: 删除 ProductionMaterialRequestRepository
  - [x] SubTask 9.4: 删除 ProductionMaterialRequestService
  - [x] SubTask 9.5: 删除 ProductionMaterialRequestConverter
  - [x] SubTask 9.6: 删除相关 DTO/VO/Query

- [x] Task 10: 前端调整
  - [x] SubTask 10.1: 删除 productionMaterialRequestApi.ts
  - [x] SubTask 10.2: 更新相关页面组件

## Phase 6: 测试验证

- [x] Task 11: 编写/更新测试用例
  - [x] SubTask 11.1: 物料需求计算测试
  - [x] SubTask 11.2: 采购收料测试
  - [x] SubTask 11.3: 生产发料测试
  - [x] SubTask 11.4: 核料测试

- [x] Task 12: 运行测试并修复问题
  - [x] SubTask 12.1: 运行后端测试 ./mvnw test
  - [x] SubTask 12.2: 运行前端类型检查 npm run typecheck

# Task Dependencies

- Task 2 depends on Task 1
- Task 3 depends on Task 1, Task 2
- Task 4 depends on Task 3
- Task 5, Task 6, Task 7 depend on Task 3
- Task 8 depends on Task 1, Task 2, Task 7
- Task 9 depends on Task 8
- Task 10 depends on Task 9
- Task 11 depends on Task 9, Task 10
- Task 12 depends on Task 11
