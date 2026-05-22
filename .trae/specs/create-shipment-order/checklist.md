# Checklist

## 后端检查项

- [x] ShipmentOrderStatus 枚举定义正确（DRAFT、EFFECTIVE）
- [x] ShipmentOrder 实体继承 AbstractDomainRoot
- [x] ShipmentOrder 实体包含所有必需属性（进舱编号、收料工厂、客户、货物类型、物流字段）
- [x] ShipmentOrder 实体生命周期方法正确（submit、revoke、canDelete）
- [x] ShipmentOrderGood 实体与 ShipmentOrder 关联正确（@ManyToOne）
- [x] ShipmentOrderGood 实体包含所有必需属性（类型、包装单位、预计/实际数据、进舱标志）
- [x] ShipmentOrderRepository 继承 DomainRepository
- [x] ShipmentOrderAction 实现正确（edit、submit、delete、revoke 权限）
- [x] ShipmentOrderActionChecker 根据状态判断权限正确
- [x] ShipmentOrderDto 包含 $action 字段和 goods 列表
- [x] ShipmentOrderDto 外键字段成对出现（xxxId + xxxVo）
- [x] ShipmentOrderConverter 补平外键字段正确
- [x] ShipmentOrderConverter 挂 $action 权限正确
- [x] ShipmentOrderService 所有方法实现正确（query、save、submit、delete、revoke、saveGoods、deleteGoods）
- [x] ShipmentOrderService 物料类型自动生成发票号逻辑正确
- [x] ShipmentOrderController REST API 定义正确（路由命名：shipmentOrder.xxx）
- [x] 数据库迁移脚本创建表结构正确（shipment_order、shipment_order_good）
- [x] 后端测试通过（`./mvnw test`）

## 前端检查项

- [x] ShipmentOrderStatus.ts 枚举定义正确
- [x] SysDictionary 注册 ShipmentOrderStatus 字典
- [x] ShipmentOrderDto.ts 定义正确（包含 $action 和 goods）
- [x] ShipmentOrderGoodDto.ts 定义正确
- [x] ShipmentOrderQuery.ts 定义正确
- [x] shipmentOrderApi.ts 所有方法定义正确（标准 CRUD + 商品明细 API）
- [x] ShipmentOrderMgr.vue 列表页实现正确
- [x] ShipmentOrderMgr.vue 查询表单字段正确
- [x] ShipmentOrderMgr.vue 表格列使用 appGridFormatter 格式化
- [x] ShipmentOrderMgr.vue 创建弹窗字段正确（客户、货物类型）
- [x] ShipmentOrderEdit.vue 详情页实现正确
- [x] ShipmentOrderEdit.vue HeroHeader 显示关键信息正确
- [x] ShipmentOrderEdit.vue 基本信息表单字段正确
- [x] ShipmentOrderEdit.vue 按钮权限控制使用 $action（不在前端创建 service）
- [x] ShipmentOrderGoods.vue 行编辑模式实现正确
- [x] ShipmentOrderGoods.vue 使用 useArrayEditor 管理编辑状态
- [x] ShipmentOrderGoods.vue 表格列定义正确（预计/实际数据、进舱标志）
- [x] ShipmentOrderGoods.vue 批量保存功能正确
- [x] 前端类型检查通过（`npm run typecheck`）

## 代码规范检查项

- [x] 后端代码遵循分层规范（Domain/Service/Manager/Controller）
- [x] 后端代码使用锚点注释（公式、规则）
- [x] 后端代码字段注释正确（来源、用途）
- [x] 前端代码遵循组件层级规范
- [x] 前端代码 Props 设计正确（数据 Props、事件 Props）
- [x] 前端代码使用 Hooks 正确（useDataGrid、useDataDetail、useArrayEditor）
- [x] 前端代码不使用魔法字符串判断状态
- [x] 前端代码使用字典渲染状态列
- [x] 前端代码空值处理正确（不批量加占位符）

## 功能检查项

- [x] 创建出货单功能正常（选择客户、货物类型）
- [x] 编辑出货单功能正常（仅草稿可编辑）
- [x] 提交出货单功能正常（草稿→生效）
- [x] 撤销出货单功能正常（生效→草稿）
- [x] 删除出货单功能正常（仅草稿可删除）
- [x] 物料类型自动生成发票号功能正常
- [x] 商品明细行编辑功能正常（新增、编辑、删除、批量保存）
- [x] 商品明细数据保存正确
- [x] 按钮权限控制正确（使用后端 Action 机制）
