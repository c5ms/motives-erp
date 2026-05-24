# Tasks

- [x] Task 1: 修改创建页面表单字段
  - [x] SubTask 1.1: ShipmentOrderMgr.vue 添加客户、货物类型、走货发票号、交付日期、收料工厂字段
  - [x] SubTask 1.2: 所有字段设为必填，添加表单校验规则
  - [x] SubTask 1.3: handleCreate 初始化默认值

- [x] Task 2: 修改后端必填校验
  - [x] SubTask 2.1: ShipmentOrderService.save() 添加走货发票号、收料工厂必填校验
  - [x] SubTask 2.2: 更新注释说明创建后不可修改的字段

- [x] Task 3: 修改编辑页面布局
  - [x] SubTask 3.1: ShipmentOrderEdit.vue 使用 fieldset 划分"走货信息"和"订舱信息"
  - [x] SubTask 3.2: 走货信息组包含：客户、货物类型、走货发票号、交付日期、收料工厂
  - [x] SubTask 3.3: 订舱信息组包含：进舱编号、启运港、目的港、运输方式、发货人、收货人、收货地址、通知人、装运联系人、箱型、箱量、包装描述、备注
  - [x] SubTask 3.4: 收料工厂字段设为 disabled（创建后不可修改）

- [x] Task 4: 验证
  - [x] SubTask 4.1: 后端编译测试通过
  - [x] SubTask 4.2: 前端类型检查通过

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3 依赖 Task 1
- Task 4 依赖 Task 1, Task 2, Task 3
