# Tasks

> **重要提醒**：开发前端任务（Task 6-9）时，必须参考原始需求文档 `/Users/wangzc/codes_motives/motives-erp/dev/开发中/重构物料出运.md` 中的详细交互设计，包括：
> - 弹窗设计（选择采购合同、选择合同条目）
> - 交互细节（双击选择、批量填写、数量校验提示）
> - 界面布局（ShipmentOrderEdit.vue 新增面板）

- [ ] Task 1: 数据模型变更 - MaterialShipment 添加 shipmentOrderId 字段
  - [ ] SubTask 1.1: MaterialShipment 实体添加 shipmentOrderId 字段（必填）
  - [ ] SubTask 1.2: MaterialShipment.exportOrderId 改为可选
  - [ ] SubTask 1.3: MaterialShipmentDto 添加 shipmentOrderId 和 shipmentOrderVo 字段
  - [ ] SubTask 1.4: MaterialShipmentConverter 补平外键字段转换

- [ ] Task 2: 数据库迁移脚本
  - [ ] SubTask 2.1: 创建迁移脚本添加 shipment_order_id 列
  - [ ] SubTask 2.2: 迁移数据：从 export_order 关联获取 shipment_order_id

- [ ] Task 3: 后端接口开发 - 物料出货管理
  - [ ] SubTask 3.1: 创建 AddMaterialFromContractCommand 命令对象
  - [ ] SubTask 3.2: ShipmentOrderService 实现 addMaterialsFromContract 方法
  - [ ] SubTask 3.3: ShipmentOrderService 实现 removeMaterial 方法
  - [ ] SubTask 3.4: ShipmentOrderService 实现 listMaterials 方法
  - [ ] SubTask 3.5: ShipmentOrderService 实现 updateMaterialExports 方法
  - [ ] SubTask 3.6: ShipmentOrderController 添加对应 API 接口

- [ ] Task 4: 后端业务规则实现
  - [ ] SubTask 4.1: 实现可用数量计算（采购数量 - 已结算数量）
  - [ ] SubTask 4.2: 实现数量校验（出货数量 ≤ 可用数量）
  - [ ] SubTask 4.3: 实现移除校验（exportOrderId == null）
  - [ ] SubTask 4.4: 实现 ExportOrder 创建时批量设置 exportOrderId
  - [ ] SubTask 4.5: 实现 ExportOrder 存在时禁止添加物料出货

- [ ] Task 5: 前端 API 封装
  - [ ] SubTask 5.1: shipmentOrderApi 添加 addMaterialsFromContract 方法
  - [ ] SubTask 5.2: shipmentOrderApi 添加 removeMaterial 方法
  - [ ] SubTask 5.3: shipmentOrderApi 添加 listMaterials 方法
  - [ ] SubTask 5.4: shipmentOrderApi 添加 updateMaterialExports 方法

- [ ] Task 6: 前端界面开发 - 物料出货面板
  - [ ] SubTask 6.1: ShipmentOrderEdit.vue 添加物料出货面板
  - [ ] SubTask 6.2: 添加"添加物料"按钮
  - [ ] SubTask 6.3: 添加物料出货列表表格
  - [ ] SubTask 6.4: 添加移除和编辑操作按钮

- [ ] Task 7: 前端界面开发 - 采购合同选择弹窗
  - [ ] SubTask 7.1: 创建 PurchaseOrderSelectDialog 组件
  - [ ] SubTask 7.2: 实现合同查询功能（合同编号模糊查询、状态筛选）
  - [ ] SubTask 7.3: 实现双击选择并打开合同条目弹窗

- [ ] Task 8: 前端界面开发 - 合同条目选择弹窗
  - [ ] SubTask 8.1: 创建 PurchaseOrderEntrySelectDialog 组件
  - [ ] SubTask 8.2: 实现条目列表显示（物料编码、名称、款式、单价、数量、可用数量）
  - [ ] SubTask 8.3: 实现可用数量计算和显示（采购数量 - 已结算数量）
  - [ ] SubTask 8.4: 实现可用数量为 0 时禁止勾选
  - [ ] SubTask 8.5: 实现批量填写出货信息表单
  - [ ] SubTask 8.6: 实现数量校验实时提示

- [ ] Task 9: 前端业务逻辑实现
  - [ ] SubTask 9.1: 实现批量填写应用到所有选中条目
  - [ ] SubTask 9.2: 实现出口数量默认值（= 可用数量）
  - [ ] SubTask 9.3: 实现数量校验（超过可用数量提示）
  - [ ] SubTask 9.4: 实现确认添加调用后端接口

- [ ] Task 10: ExportOrder 创建流程调整
  - [ ] SubTask 10.1: ExportOrder 创建时批量设置 MaterialShipment.exportOrderId
  - [ ] SubTask 10.2: ExportOrder 存在时禁止添加物料出货（前端提示）
  - [ ] SubTask 10.3: ExportOrder 存在时禁止添加物料出货（后端校验）

- [ ] Task 11: 测试验证
  - [ ] SubTask 11.1: 后端单元测试 - 物料出货添加功能
  - [ ] SubTask 11.2: 后端单元测试 - 物料出货移除功能
  - [ ] SubTask 11.3: 后端单元测试 - 数量校验功能
  - [ ] SubTask 11.4: 后端单元测试 - ExportOrder 创建关联功能
  - [ ] SubTask 11.5: 前端功能测试 - 完整添加物料流程
  - [ ] SubTask 11.6: 前端功能测试 - 数量校验提示

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 3]
- [Task 5] depends on [Task 3]
- [Task 6] depends on [Task 5]
- [Task 7] depends on [Task 5]
- [Task 8] depends on [Task 7]
- [Task 9] depends on [Task 8]
- [Task 10] depends on [Task 4]
- [Task 11] depends on [Task 1, Task 2, Task 3, Task 4, Task 5, Task 6, Task 7, Task 8, Task 9, Task 10]
