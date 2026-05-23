# 任务列表

## 后端任务

- [x] Task 1: 重命名 ShipmentOrderGood 字段
  - [x] SubTask 1.1: 将 `isLoaded` 字段重命名为 `isStocked`
  - [x] SubTask 1.2: 更新 `@Column(name = "is_loaded")` 为 `@Column(name = "is_stocked")`
  - [x] SubTask 1.3: 更新 `tidy()` 方法中的字段引用

- [x] Task 2: 扩展 ShipmentOrderService
  - [x] SubTask 2.1: 新增 `markGoodStocked(Long goodId, Boolean isStocked)` 方法
  - [x] SubTask 2.2: 方法内部调用 `shipmentOrderGoodRepository.require(goodId)` 获取实体
  - [x] SubTask 2.3: 设置 `ShipmentOrderGood.isStocked = isStocked`
  - [x] SubTask 2.4: 保存实体

- [x] Task 3: 扩展 ShipmentOrderController
  - [x] SubTask 3.1: 新增 `markGoodStocked` 接口
  - [x] SubTask 3.2: API 路径: `shipmentOrder.markGoodStocked`
  - [x] SubTask 3.3: 参数: `goodId`, `isStocked`
  - [x] SubTask 3.4: 返回类型: `void`

- [x] Task 4: 更新 DTO 和 Converter
  - [x] SubTask 4.1: `ShipmentOrderGoodDto.isLoaded` 重命名为 `isStocked`
  - [x] SubTask 4.2: 更新 Converter 中的字段映射

- [x] Task 5: 数据库迁移脚本
  - [x] SubTask 5.1: 创建迁移脚本，将 `is_loaded` 列重命名为 `is_stocked`

## 前端任务

- [x] Task 6: 修改 shipmentOrderApi.ts
  - [x] SubTask 6.1: 新增 `markGoodStocked(goodId: number, isStocked: boolean)` 方法
  - [x] SubTask 6.2: API 路径: `shipmentOrder.markGoodStocked`

- [x] Task 7: 修改 ShipmentOrderGoodDto.ts
  - [x] SubTask 7.1: 将 `isLoaded` 字段重命名为 `isStocked`

- [x] Task 8: 更新前端页面
  - [x] SubTask 8.1: 搜索并替换 `isLoaded` 为 `isStocked`

# 任务依赖关系

- Task 2 依赖 Task 1（Service 需要使用新字段名）
- Task 3 依赖 Task 2（Controller 需要 Service 方法）
- Task 4 依赖 Task 1（DTO 需要使用新字段名）
- Task 5 依赖 Task 1-4（数据库迁移需要在代码修改后执行）
- Task 7 依赖 Task 1（前端 DTO 需要使用新字段名）
- Task 8 依赖 Task 7（前端页面需要 DTO 更新）

# 并行任务

以下任务可以并行执行：
- Task 1 和 Task 6（后端和前端任务可以同时进行）
- Task 4 和 Task 7（DTO 更新可以同时进行）
