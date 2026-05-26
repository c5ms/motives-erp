# Checklist

## 数据模型变更
- [ ] MaterialShipment 实体添加 shipmentOrderId 字段（必填）
- [ ] MaterialShipment.exportOrderId 改为可选
- [ ] MaterialShipmentDto 添加 shipmentOrderId 和 shipmentOrderVo 字段
- [ ] MaterialShipmentConverter 正确转换外键字段

## 数据库迁移
- [ ] 迁移脚本添加 shipment_order_id 列
- [ ] 数据迁移正确：从 export_order 关联获取 shipment_order_id

## 后端接口
- [ ] ShipmentOrderController 提供 addMaterialsFromContract 接口
- [ ] ShipmentOrderController 提供 removeMaterial 接口
- [ ] ShipmentOrderController 提供 listMaterials 接口
- [ ] ShipmentOrderController 提供 updateMaterialExports 接口
- [ ] AddMaterialFromContractCommand 命令对象定义完整

## 后端业务规则
- [ ] 可用数量计算正确（采购数量 - 已结算数量）
- [ ] 数量校验：出货数量 ≤ 可用数量
- [ ] 移除校验：exportOrderId == null 时允许移除
- [ ] ExportOrder 创建时批量设置 MaterialShipment.exportOrderId
- [ ] ExportOrder 存在时禁止添加物料出货

## 前端 API 封装
- [ ] shipmentOrderApi.addMaterialsFromContract 方法正确
- [ ] shipmentOrderApi.removeMaterial 方法正确
- [ ] shipmentOrderApi.listMaterials 方法正确
- [ ] shipmentOrderApi.updateMaterialExports 方法正确

## 前端界面 - 物料出货面板
- [ ] ShipmentOrderEdit.vue 显示物料出货面板
- [ ] "添加物料"按钮显示正确
- [ ] 物料出货列表表格显示正确
- [ ] 移除和编辑操作按钮显示正确（exportOrderId==null 时可用）

## 前端界面 - 采购合同选择弹窗
- [ ] PurchaseOrderSelectDialog 组件创建完成
- [ ] 合同查询功能正常（合同编号模糊查询、状态筛选）
- [ ] 双击合同行打开合同条目弹窗

## 前端界面 - 合同条目选择弹窗
- [ ] PurchaseOrderEntrySelectDialog 组件创建完成
- [ ] 条目列表显示正确（物料编码、名称、款式、单价、数量、可用数量）
- [ ] 可用数量计算正确（采购数量 - 已结算数量）
- [ ] 可用数量为 0 时显示"已全部出货"并禁止勾选
- [ ] 批量填写出货信息表单显示正确
- [ ] 数量校验实时提示正确（超过可用数量时提示）

## 前端业务逻辑
- [ ] 批量填写正确应用到所有选中条目
- [ ] 出口数量默认值正确（= 可用数量）
- [ ] 数量校验提示正确
- [ ] 确认添加正确调用后端接口

## ExportOrder 创建流程
- [ ] ExportOrder 创建时批量设置 MaterialShipment.exportOrderId
- [ ] ExportOrder 存在时前端禁止添加物料出货并提示
- [ ] ExportOrder 存在时后端校验禁止添加物料出货

## 测试验证
- [ ] 后端单元测试通过 - 物料出货添加功能
- [ ] 后端单元测试通过 - 物料出货移除功能
- [ ] 后端单元测试通过 - 数量校验功能
- [ ] 后端单元测试通过 - ExportOrder 创建关联功能
- [ ] 前端功能测试通过 - 完整添加物料流程
- [ ] 前端功能测试通过 - 数量校验提示
- [ ] 后端测试命令 `./mvnw test` 通过
- [ ] 前端类型检查命令 `npm run typecheck` 通过
