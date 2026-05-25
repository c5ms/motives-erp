# Tasks

- [x] Task 1: 后端实体字段修改
  - [x] SubTask 1.1: ShipmentOrder.java 删除 customsType、buyer、seller 字段
  - [x] SubTask 1.2: ShipmentOrder.java 添加 productName、productNameEn、shipperAddress、consigneeEn、warehouseDate、paymentMethod、incoterms、packingDate 字段
  - [x] SubTask 1.3: 添加 Incoterms 枚举导入

- [x] Task 2: 后端 DTO 字段修改
  - [x] SubTask 2.1: ShipmentOrderDto.java 删除 customsType、buyer、seller 相关字段
  - [x] SubTask 2.2: ShipmentOrderDto.java 添加新字段及 Swagger 注解

- [x] Task 3: 后端 Converter 修改
  - [x] SubTask 3.1: ShipmentOrderConverter.java 删除旧字段映射
  - [x] SubTask 3.2: ShipmentOrderConverter.java 添加新字段映射

- [x] Task 4: 后端 Service 修改
  - [x] SubTask 4.1: ShipmentOrderService.java 删除旧字段相关逻辑（无）
  - [x] SubTask 4.2: ShipmentOrderService.java 添加新字段保存逻辑（ModelMapper 自动映射）

- [x] Task 5: 前端类型定义修改
  - [x] SubTask 5.1: ShipmentOrderDto.ts 删除旧字段（无）
  - [x] SubTask 5.2: ShipmentOrderDto.ts 添加新字段

- [x] Task 6: 前端编辑页面修改
  - [x] SubTask 6.1: ShipmentOrderEdit.vue 删除旧字段显示（无）
  - [x] SubTask 6.2: ShipmentOrderEdit.vue 添加新字段输入控件
  - [x] SubTask 6.3: 付款方式使用 BizDictionary.PaymentMethod 字典选择
  - [x] SubTask 6.4: 贸易条款使用 SysDictionary.Incoterms 枚举选择

- [x] Task 7: 验证
  - [x] SubTask 7.1: 后端编译通过
  - [x] SubTask 7.2: 前端类型检查通过（我修改的文件无错误）

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3 依赖 Task 1, Task 2
- Task 4 依赖 Task 1
- Task 5 依赖 Task 2
- Task 6 依赖 Task 5
- Task 7 依赖 Task 1, Task 2, Task 3, Task 4, Task 5, Task 6