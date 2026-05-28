# 订舱单属性设计优化计划（修订版）

## 一、变更内容

### 1. 字段变更
| 操作 | 字段 | 说明 |
|------|------|------|
| 删除 | loadingContact | 装运联系人 |
| 重命名 | remark → bookingInstruction | 备注 → 订舱说明 |
| 新增 | remark | 备注（订舱单处理时用） |
| 新增 | containerMode | 箱装（爆箱/拼箱） |

### 2. 从出货单创建订舱委托时补充字段
用户通过出货单生成订舱委托时，可以补充以下字段（非必填）：
- 订舱说明（bookingInstruction）
- 箱型（containerType）
- 箱量（containerQuantity）
- 箱装（containerMode）

## 二、实施步骤

### 后端变更

1. **ShipmentBooking.java**
   - 删除 loadingContact
   - remark → bookingInstruction
   - 新增 remark
   - 新增 containerMode

2. **ShipmentBookingDto.java**
   - 同步上述字段变更

3. **CreateBookingFromShipmentOrderCommand.java**
   - 新增 bookingInstruction、containerType、containerQuantity、containerMode 字段（非必填）

4. **ShipmentBookingService.createFromShipmentOrder()**
   - 接收并设置这些字段

5. **撤销 submit() 中的必填校验**
   - 删除刚才添加的订舱说明、箱型、箱量、箱装必填校验

### 前端变更

1. **ShipmentBookingDto.ts**
   - 同步字段变更

2. **CreateBookingDialog.vue**
   - 新增订舱说明、箱型、箱量、箱装输入框（非必填）

3. **shipmentBookingApi.ts**
   - 更新 createFromShipmentOrder 参数

### 数据库变更

| 操作 | SQL |
|------|-----|
| 删除列 | `ALTER TABLE shipment_booking DROP COLUMN loading_contact;` |
| 重命名列 | `ALTER TABLE shipment_booking CHANGE COLUMN remark booking_instruction VARCHAR(1000);` |
| 新增列 | `ALTER TABLE shipment_booking ADD COLUMN remark VARCHAR(1000);` |
| 新增列 | `ALTER TABLE shipment_booking ADD COLUMN container_mode VARCHAR(20);` |