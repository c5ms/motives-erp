# Checklist

## 后端检查

- [ ] ShipmentOrderStatus 状态枚举修改完成（DRAFT/BOOKED/SHIPPED）
- [ ] markBooked 进舱编号必填校验完成
- [ ] save 预计数量必填校验完成
- [ ] saveGoods 预计/实际数量编辑权限完成
- [ ] markShipped 状态流转逻辑正确（BOOKED → SHIPPED）
- [ ] ExportOrderService 创建条件修改完成（status == SHIPPED）
- [ ] DTO 和 Converter 更新完成
- [ ] 数据库迁移脚本创建完成
- [ ] 后端编译通过

## 前端检查

- [ ] ShipmentOrderEdit 按钮权限调整完成
- [ ] ShipmentOrderEdit 字段编辑权限调整完成
- [ ] ShipmentOrderMgr 状态显示更新完成
- [ ] ShipmentOrderGoods 编辑权限调整完成
- [ ] SysDictionary 字典更新完成
- [ ] 前端类型检查通过

## 功能检查

- [ ] DRAFT → BOOKED 状态流转正确
- [ ] BOOKED → SHIPPED 状态流转正确
- [ ] 进舱编号必填校验正确（未填写时提示"请填写进舱编号"）
- [ ] 预计数量必填校验正确（未填写时提示"请填写预计数量"）
- [ ] 实际数量编辑权限正确（DRAFT 禁用，BOOKED 可编辑）
- [ ] 按钮权限正确（DRAFT：编辑、删除、标记已订舱；BOOKED：录入实际数量、标记已发货；SHIPPED：创建出口单）

## 状态流转检查

| 场景 | 前置状态 | 操作 | 后置状态 | 检查 |
|------|----------|------|----------|------|
| 创建出货单 | 无 | 保存 | DRAFT | [ ] |
| 标记已订舱 | DRAFT | markBooked | BOOKED | [ ] |
| 录入实际数量 | BOOKED | saveGoods | BOOKED | [ ] |
| 标记已发货 | BOOKED | markShipped | SHIPPED | [ ] |
| 创建出口单 | SHIPPED | 创建 | ExportOrder | [ ] |
| 删除出货单 | DRAFT | delete | 无 | [ ] |