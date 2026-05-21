# Tasks

- [x] Task 1: 详情页动态区域显示
  - [x] SubTask 1.1: 在 DeliveryRequestDetail.vue 中引入 ShipmentProgress 和 CustomsProgress 枚举
  - [x] SubTask 1.2: 添加 computed 属性判断是否需要出运（shipmentProgress !== ShipmentProgress.NA.name）
  - [x] SubTask 1.3: 添加 computed 属性判断是否需要报关（customsProgress !== CustomsProgress.NA.name）
  - [x] SubTask 1.4: 出运信息区域添加 v-if 条件渲染
  - [x] SubTask 1.5: 报关信息区域添加 v-if 条件渲染
  - [x] SubTask 1.6: 需要出运时出运字段添加必填标记（红色星号）
  - [x] SubTask 1.7: 需要报关时报关方向下拉添加必填校验

- [x] Task 2: 列表页删除报关模式列
  - [x] SubTask 2.1: 在 DeliveryRequestMgr.vue 中找到报关模式列配置
  - [x] SubTask 2.2: 删除报关模式列配置
  - [x] SubTask 2.3: 确认物流状态列和报关状态列保留

- [x] Task 3: 新建弹窗删除报关方向字段
  - [x] SubTask 3.1: 在 DeliveryRequestCreate.vue 中找到报关方向字段
  - [x] SubTask 3.2: 删除报关方向字段配置

- [x] Task 4: HeroHeader 元信息显示
  - [x] SubTask 4.1: 在 DeliveryRequestHeroHeader.vue 中引入 CustomsProgress 枚举
  - [x] SubTask 4.2: 添加 computed 属性判断报关状态
  - [x] SubTask 4.3: customsProgress !== NA 时显示报关方向标签
  - [x] SubTask 4.4: customsProgress === NA 时显示"不需要报关"

- [x] Task 5: 验证
  - [x] SubTask 5.1: 运行前端类型检查 `npm run typecheck`（通过）

# Task Dependencies
- Task 1、Task 2、Task 3、Task 4 可并行
- Task 5 依赖 Task 1-4 完成