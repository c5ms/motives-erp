# Tasks

- [x] Task 1: 后端实体层增加 Company 字段
  - [x] SubTask 1.1: MaterialShipment 实体增加 `Company company` 字段（ManyToOne 关联）
  - [x] SubTask 1.2: MaterialShipmentDto 已有 company 和 currency 字段，无需修改

- [x] Task 2: 后端转换层修改 Company 和 Currency 读取逻辑
  - [x] SubTask 2.1: MaterialShipmentConverter.toDto 方法修改 company 转换逻辑，优先级：MaterialShipment.company → MaterialBatch.company → PurchaseOrder.company
  - [x] SubTask 2.2: MaterialShipmentConverter.toDto 方法修改 currency 转换逻辑，优先级：MaterialShipment.currency → MaterialBatch.purchaseCurrency → PurchaseOrder.currency

- [x] Task 3: 后端服务层处理 Company 和 Currency 设置
  - [x] SubTask 3.1: 查找 MaterialShipment 创建逻辑，在创建时从 MaterialBatch.company 设置到 MaterialShipment.company
  - [x] SubTask 3.2: 查找 MaterialShipment 创建逻辑，在创建时从 MaterialBatch.purchaseCurrency 设置到 MaterialShipment.currency

- [x] Task 4: 执行测试验证
  - [x] SubTask 4.1: 执行后端测试 `./mvnw test`
  - [x] SubTask 4.2: 执行前端类型检查 `npm run typecheck`

# Task Dependencies
- Task 2 依赖 Task 1
- Task 3 依赖 Task 1
- Task 4 依赖所有前置任务完成