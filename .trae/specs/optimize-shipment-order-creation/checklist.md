# Checklist

## 后端检查

- [x] DomainConstants新增BIZ_SHIPMENT_INVOICE业务类型码
- [x] ShipmentOrderService创建逻辑修改完成（保存时生成发票号）
- [x] 状态流转逻辑确认正确（markBooked、markShipped、revoke）
- [x] ShipmentOrderConverter转换逻辑正确
- [x] 后端编译通过
- [x] 后端单元测试通过

## 前端检查

- [x] ShipmentOrderMgr创建表单简化完成
- [x] ShipmentOrderEdit编辑页面调整完成
- [x] DTO类型定义确认正确
- [x] 前端类型检查通过

## 功能检查

- [x] 创建出货单只需填写出货日期
- [x] 保存后自动生成走货发票号
- [x] 发票号格式正确（INV + yyMMdd + 5位流水号）
- [x] 后续可补充客户和货物类型
- [x] 状态流转正确（DRAFT → EFFECTIVE → COMPLETED）
- [x] 按钮权限控制正确

## 状态流转检查

| 场景 | 预期状态 | 预期shipmentProgress | 检查 |
|------|----------|---------------------|------|
| 创建出货单 | DRAFT | PENDING | [x] |
| 标记已订舱 | EFFECTIVE | ONGOING | [x] |
| 标记已发货 | EFFECTIVE | COMPLETED | [x] |
| 撤销 | DRAFT | PENDING | [x] |
| 删除 | - | - | [x] (仅DRAFT可删) |
