# Checklist

## 后端变更
- [x] DeliveryRequest.java 的 import 已改为 ShipmentProgress
- [x] DeliveryRequest.java 字段已改为 `ShipmentProgress shipmentProgress`
- [x] DeliveryRequest.java 所有业务校验和状态设置已更新
- [x] DeliveryRequestDto.java 的 import 已改为 ShipmentProgress
- [x] DeliveryRequestDto.java 字段已改为 `ShipmentProgress shipmentProgress`
- [x] DeliveryBookingService.java 注释已更新
- [x] DeliveryProgress.java 文件已删除

## 前端变更
- [x] DeliveryRequestDto.ts 字段已改为 shipmentProgress
- [x] SysDictionary.ts 已删除 DeliveryProgress 映射
- [x] DeliveryRequestMgr.vue 已改用 SysDictionary.ShipmentProgress

## 数据库迁移
- [x] Flyway 迁移脚本已创建

## 验证
- [x] `./mvnw test` 通过
- [x] `npm run typecheck` 通过