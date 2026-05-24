# Tasks

## 后端任务

- [x] Task 1: 新增走货发票业务类型码
  - [x] 1.1: 在 `DomainConstants.java` 新增 `BIZ_SHIPMENT_INVOICE = "INV"`
  - **参考**: `DomainConstants.java` 现有业务类型码定义

- [x] Task 2: 修改ShipmentOrderService创建逻辑
  - [x] 2.1: 修改 `save()` 方法，新建时生成走货发票号
  - [x] 2.2: 使用 `ServiceUtils.nextNo(DomainConstants.BIZ_SHIPMENT_INVOICE)` 生成发票号
  - [x] 2.3: 客户字段改为可选
  - [x] 2.4: 货物类型字段改为可选
  - [x] 2.5: 出货日期必填校验
  - **参考**: `ShipmentOrderService.save()` 方法
  - **参考**: `ServiceUtils.nextNo()` 方法

- [x] Task 3: 确认状态流转逻辑
  - [x] 3.1: 确认 `markBooked()` 方法正确（DRAFT → EFFECTIVE，PENDING → ONGOING）
  - [x] 3.2: 确认 `markShipped()` 方法正确（ONGOING → COMPLETED）
  - [x] 3.3: 确认 `revoke()` 方法正确（EFFECTIVE → DRAFT）
  - **参考**: `ShipmentOrderService.java` 现有方法

- [x] Task 4: 修改ShipmentOrderConverter
  - [x] 4.1: 确保转换逻辑正确处理可选字段
  - **参考**: `ShipmentOrderConverter.java`

## 前端任务

- [x] Task 5: 修改ShipmentOrderMgr创建表单
  - [x] 5.1: 创建表单只保留出货日期字段（必填）
  - [x] 5.2: 移除客户选择器
  - [x] 5.3: 移除货物类型选择器
  - **参考**: `ShipmentOrderMgr.vue` 现有创建表单
  - **参考**: `doc/frontend/page-advanced.md` 高级页面开发规范

- [x] Task 6: 修改ShipmentOrderEdit编辑页面
  - [x] 6.1: 客户字段改为可选
  - [x] 6.2: 货物类型字段改为可选
  - [x] 6.3: 出货日期保持必填
  - [x] 6.4: 显示走货发票号（只读）
  - [x] 6.5: 确认按钮权限控制正确
  - **参考**: `ShipmentOrderEdit.vue` 现有编辑表单

- [x] Task 7: 更新DTO类型定义
  - [x] 7.1: 确认 `ShipmentOrderDto` 字段类型正确
  - **参考**: `ShipmentOrderDto.ts`

## 验证任务

- [x] Task 8: 验证功能完整性
  - [x] 8.1: 验证创建出货单只需填写出货日期
  - [x] 8.2: 验证保存后自动生成走货发票号
  - [x] 8.3: 验证发票号格式正确（INV + yyMMdd + 5位流水号）
  - [x] 8.4: 验证后续可补充客户和货物类型
  - [x] 8.5: 验证状态流转正确（DRAFT → EFFECTIVE → COMPLETED）
  - [x] 8.6: 验证按钮权限控制正确
  - [x] 8.7: 验证前后端编译通过

# Task Dependencies

- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 2]
- [Task 5] depends on [Task 2]
- [Task 6] depends on [Task 2]
- [Task 8] depends on [Task 5, Task 6]
