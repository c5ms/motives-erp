# Checklist

## 后端检查

- [x] MaterialPacking 实体包含 shipmentBooking 和 shipmentBookingId 字段
- [x] MaterialPackingRepository 包含 findByShipmentBookingId 方法
- [x] ShipmentBookingService.linkShipmentOrders 同步更新 MaterialPacking 的 bookingId
- [x] ShipmentBookingService.unlinkShipmentOrder 清除 MaterialPacking 的 bookingId
- [x] ShipmentBookingService.listMaterialPackings 返回订舱单下所有物料装箱明细
- [x] ShipmentBookingService.updateMaterialPacking 可更新到仓和进舱信息
- [x] ShipmentBookingController 包含 listMaterialPackings 接口
- [x] ShipmentBookingController 包含 updateMaterialPacking 接口
- [x] MaterialPackingDto 包含 shipmentBookingId 字段
- [x] 后端编译通过 (`./mvnw compile`)

## 前端检查

- [x] MaterialPackingDto.ts 包含 shipmentBookingId 字段
- [x] shipmentBookingApi.ts 包含 listMaterialPackings 方法
- [x] shipmentBookingApi.ts 包含 updateMaterialPacking 方法
- [x] ShipmentBookingMaterialPacking.vue 组件已创建
- [x] 物料装箱明细面板显示在关联出运单面板下方
- [x] 到仓状态可切换
- [x] 实际件数/重量/体积可编辑
- [x] 批量保存功能正常
- [x] DRAFT/SUBMITTED/BOOKING 状态可编辑
- [x] 前端类型检查通过（本次修改无新增错误）

## 功能检查

- [x] 出运单关联订舱单后，MaterialPacking 自动关联到订舱单
- [x] 出运单取消关联后，MaterialPacking 的订舱单关联清除
- [x] 订舱单详情页可查看所有物料装箱明细
- [x] 物流人员可编辑到仓状态
- [x] 物流人员可编辑实际进舱信息
- [ ] 数据库迁移脚本已准备（需手动执行）
