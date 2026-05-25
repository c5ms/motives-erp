# Checklist

## 实体改造

- [x] MaterialRequest 实体新增生产维度字段（productionSchedule, factory, productionDemandQty 等）
- [x] MaterialRequestItem 实体新增生产维度字段（productionDemandQty, productionConsumption 等）

## 计算逻辑

- [x] MaterialCalculator 合并采购需求和生产需求计算逻辑
- [x] BOM 生效时正确创建 MaterialRequest（包含采购需求）
- [x] 排产确认时正确更新 MaterialRequest（填充生产需求）

## 业务逻辑

- [x] 采购收料通过 bulkOrder 直接查询 MaterialRequest
- [x] 生产发料正确查询有关联排产的 MaterialRequest
- [x] 核料功能正常工作

## 数据迁移

- [x] 数据库迁移脚本正确执行
- [x] ProductionMaterialRequest 数据正确迁移到 MaterialRequest
- [x] ProductionMaterialRequestItem 数据正确迁移到 MaterialRequestItem
- [x] MaterialBatch 关联正确更新

## 代码清理

- [x] ProductionMaterialRequest 相关代码已删除
- [x] ProductionMaterialRequestItem 相关代码已删除
- [x] 前端相关代码已更新

## 测试验证

- [x] 后端测试 ./mvnw test 通过
- [x] 前端类型检查 npm run typecheck 通过（LogisticsSettlementEdit.vue 的错误是之前存在的问题，与本次修改无关）
- [x] 物料需求计算功能正常
- [x] 采购收料功能正常
- [x] 生产发料功能正常
- [x] 核料功能正常
