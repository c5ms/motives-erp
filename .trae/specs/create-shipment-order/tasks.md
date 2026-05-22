# Tasks

## 后端开发任务

- [x] Task 1: 创建 ShipmentOrderStatus 枚举
  - [x] SubTask 1.1: 定义 DRAFT、EFFECTIVE 两个状态
  - [x] SubTask 1.2: 添加 label 和 type 属性

- [x] Task 2: 创建 ShipmentOrder 实体
  - [x] SubTask 2.1: 定义基本属性（进舱编号-用户输入、收料工厂、客户、货物类型）
  - [x] SubTask 2.2: 定义物流相关属性（参考 ExportOrder）
  - [x] SubTask 2.3: 定义生命周期方法（submit、revoke、canDelete）
  - [x] SubTask 2.4: 定义状态字段和版本字段

- [x] Task 3: 创建 ShipmentOrderGood 实体
  - [x] SubTask 3.1: 定义商品明细属性（类型、包装单位、预计/实际数据、进舱标志）
  - [x] SubTask 3.2: 定义与 ShipmentOrder 的关联关系（@ManyToOne）
  - [x] SubTask 3.3: 实现 tidy() 方法（汇总计算）

- [x] Task 4: 创建 ShipmentOrderRepository
  - [x] SubTask 4.1: 继承 DomainRepository
  - [x] SubTask 4.2: 定义查询方法（findByNo、findByCustomerId）

- [x] Task 5: 创建 ShipmentOrderAction 和 ActionChecker
  - [x] SubTask 5.1: 定义 Action 类（edit、submit、delete、revoke 权限）
  - [x] SubTask 5.2: 实现 ActionChecker（根据状态判断权限）

- [x] Task 6: 创建 ShipmentOrderDto/Vo/Query
  - [x] SubTask 6.1: 定义 Dto（包含 $action 字段和 goods 列表）
  - [x] SubTask 6.2: 定义 Vo（基本信息展示）
  - [x] SubTask 6.3: 定义 Query（查询条件）

- [x] Task 7: 创建 ShipmentOrderGoodDto
  - [x] SubTask 7.1: 定义商品明细 Dto（所有属性）
  - [x] SubTask 7.2: 定义嵌套关系（关联 ShipmentOrder）

- [x] Task 8: 创建 ShipmentOrderConverter
  - [x] SubTask 8.1: 实现 toDto 方法（包含商品明细列表）
  - [x] SubTask 8.2: 实现 toQueryResult 方法（列表转换）
  - [x] SubTask 8.3: 补平外键字段（customerId、receiveFactoryId）
  - [x] SubTask 8.4: 挂 $action 权限

- [x] Task 9: 创建 ShipmentOrderService
  - [x] SubTask 9.1: 实现 query 方法（分页查询）
  - [x] SubTask 9.2: 实现 save 方法（创建/更新）
  - [x] SubTask 9.3: 实现 submit 方法（提交，物料类型生成发票号）
  - [x] SubTask 9.4: 实现 delete 方法（仅草稿可删）
  - [x] SubTask 9.5: 实现 revoke 方法（撤销）
  - [x] SubTask 9.6: 实现 saveGoods 方法（批量保存商品明细）
  - [x] SubTask 9.7: 实现 deleteGoods 方法（删除商品明细）

- [x] Task 10: 创建 ShipmentOrderController
  - [x] SubTask 10.1: 定义 REST API（query、getById、save、submit、delete、revoke）
  - [x] SubTask 10.2: 定义商品明细 API（saveGoods、deleteGoods）

- [x] Task 11: 创建数据库迁移脚本
  - [x] SubTask 11.1: 创建 shipment_order 表
  - [x] SubTask 11.2: 创建 shipment_order_good 表
  - [x] SubTask 11.3: 添加外键约束和索引

## 前端开发任务

- [x] Task 12: 创建前端枚举和字典
  - [x] SubTask 12.1: 创建 ShipmentOrderStatus.ts 枚举
  - [x] SubTask 12.2: 在 SysDictionary 中注册字典

- [x] Task 13: 创建前端 Model 层
  - [x] SubTask 13.1: 创建 ShipmentOrderDto.ts
  - [x] SubTask 13.2: 创建 ShipmentOrderGoodDto.ts
  - [x] SubTask 13.3: 创建 ShipmentOrderQuery.ts

- [x] Task 14: 创建前端 API 层
  - [x] SubTask 14.1: 创建 shipmentOrderApi.ts（标准 CRUD 方法）
  - [x] SubTask 14.2: 添加商品明细相关 API（saveGoods、deleteGoods）

- [x] Task 15: 创建列表页组件
  - [x] SubTask 15.1: 创建 ShipmentOrderMgr.vue（列表+创建弹窗）
  - [x] SubTask 15.2: 实现查询表单（编号、客户、状态等）
  - [x] SubTask 15.3: 实现表格列（使用 appGridFormatter 格式化）
  - [x] SubTask 15.4: 实现创建弹窗（选择客户、货物类型）

- [x] Task 16: 创建详情页组件
  - [x] SubTask 16.1: 创建 ShipmentOrderEdit.vue（详情页）
  - [x] SubTask 16.2: 实现 HeroHeader（显示关键信息）
  - [x] SubTask 16.3: 实现基本信息表单（物流信息、收料工厂）
  - [x] SubTask 16.4: 实现按钮权限控制（使用 $action）

- [x] Task 17: 创建商品明细组件
  - [x] SubTask 17.1: 创建 ShipmentOrderGoods.vue（行编辑模式）
  - [x] SubTask 17.2: 使用 useArrayEditor 管理编辑状态
  - [x] SubTask 17.3: 实现表格列（预计/实际数据、进舱标志）
  - [x] SubTask 17.4: 实现批量保存功能

## 测试任务

- [x] Task 18: 后端测试
  - [x] SubTask 18.1: 运行 `./mvnw test` 确保测试通过

- [x] Task 19: 前端测试
  - [x] SubTask 19.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 2 依赖 Task 1（状态枚举）
- Task 3 依赖 Task 2（主实体）
- Task 5 依赖 Task 2（实体定义）
- Task 6 依赖 Task 5（Action 定义）
- Task 8 依赖 Task 6 和 Task 7（Dto 定义）
- Task 9 依赖 Task 4、Task 8（Repository 和 Converter）
- Task 10 依赖 Task 9（Service）
- Task 11 依赖 Task 2 和 Task 3（实体定义）
- Task 15 依赖 Task 14（API）
- Task 16 依赖 Task 15（列表页）
- Task 17 依赖 Task 16（详情页）
