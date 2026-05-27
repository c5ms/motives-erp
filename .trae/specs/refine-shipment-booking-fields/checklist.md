# Checklist

## 后端检查

- [x] ShipmentBooking 实体包含 businessMode 字段
- [x] ShipmentBooking 实体包含 company 字段
- [x] ShipmentBooking.notifier 字段长度改为 1000
- [x] ShipmentBooking 已删除 customer 字段
- [x] ShipmentBooking 已删除 productName、productNameEn 字段
- [x] ShipmentBooking 已删除 consigneeType、consigneeCustomer、consigneeFactory 字段
- [x] ShipmentBooking 已删除 totalEstimatedQty、totalEstimatedWeight、totalEstimatedVolume 字段
- [x] ShipmentBooking 已删除 totalActualQty、totalActualWeight、totalActualVolume 字段
- [x] ShipmentBooking.tidy() 方法根据 businessMode 自动设置 goodType
- [x] ShipmentBookingDto 包含 businessMode 字段
- [x] ShipmentBookingDto 包含 companyId 和 companyVo 字段
- [x] ShipmentBookingDto 已删除冗余字段
- [x] ShipmentBookingConverter 包含 businessMode 映射
- [x] ShipmentBookingConverter 包含 company 转换
- [x] ShipmentBookingService 创建时校验 businessMode 和 company 必填
- [x] 后端编译通过 (`./mvnw compile`)

## 前端检查

- [x] ShipmentBookingDto.ts 包含 businessMode 字段
- [x] ShipmentBookingDto.ts 包含 companyId 和 companyVo 字段
- [x] ShipmentBookingDto.ts 已删除冗余字段
- [x] ShipmentBookingEdit.vue 包含出货类型选择组件
- [x] ShipmentBookingEdit.vue 包含出货账户选择组件
- [x] 出货类型变更时自动设置货物类型
- [x] 通知方为多行文本输入
- [x] 已删除主要客户、产品名称、收货方类型、预估/实际汇总字段
- [x] 基本信息面板布局正确（4行）
- [x] 收货方信息面板布局正确
- [x] 其他信息面板布局正确
- [x] ShipmentBookingMgr.vue 包含步骤引导
- [x] 创建界面已删除冗余字段
- [x] 前端类型检查通过 (`npm run typecheck`)

## 功能检查

- [x] 创建订舱单时必须选择出货类型
- [x] 创建订舱单时必须选择出货账户
- [x] 选择出货类型后自动设置货物类型默认值
- [x] 通知方支持多行文本输入
- [x] 详情页布局稳定
- [x] 创建界面步骤引导清晰
- [ ] 数据库迁移脚本已准备（需手动执行）
