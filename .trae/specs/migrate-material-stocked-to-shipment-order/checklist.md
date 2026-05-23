# 检查清单

## 后端检查

- [x] ShipmentOrderGood.isLoaded 已重命名为 isStocked
- [x] ShipmentOrderGood @Column 注解已更新为 is_stocked
- [x] ShipmentOrderService.markGoodStocked 方法实现正确
- [x] ShipmentOrderController.markGoodStocked 接口路径正确
- [x] DTO 和 Converter 字段已更新

## 前端检查

- [x] shipmentOrderApi.markGoodStocked 方法实现正确
- [x] ShipmentOrderGoodDto.isLoaded 已重命名为 isStocked
- [x] 前端页面字段引用已更新

## 数据库检查

- [x] 迁移脚本已创建
- [x] 列重命名正确（is_loaded → is_stocked）

## 验证检查

- [x] 后端编译通过
- [x] 前端类型检查通过
- [x] 新 API 可正常调用（标记已到仓）
- [x] 新 API 可正常调用（取消到仓）
