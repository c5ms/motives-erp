# Tasks

## 后端任务

- [x] Task 1: 新增出运委托报关信息 API
  - [x] Task 1.1: 在 `DeliveryRequestService.java` 新增 `getMissingElements(Long requestId)` 方法
  - [x] Task 1.2: 在 `DeliveryRequestService.java` 新增 `getDeclarationElements(Long requestId)` 方法
  - [x] Task 1.3: 在 `DeliveryRequestService.java` 新增 `updateElements(Long requestId, List<FillDeclarationElementCommand> commands)` 方法
  - [x] Task 1.4: 在 `DeliveryRequestController.java` 新增三个端点
  - [x] Task 1.5: 编译验证

## 前端任务

- [x] Task 2: 新增前端 API 方法
  - [x] Task 2.1: 在 `deliveryRequestApi.ts` 新增 `getMissingElements`、`getDeclarationElements`、`updateElements` 方法

- [x] Task 3: 新增报关信息面板组件
  - [x] Task 3.1: 创建 `DeliveryRequestElements.vue` 组件，复用 `useArrayEditor` + `RichCellEditor` 行编辑模式
  - [x] Task 3.2: 在 `DeliveryRequestEdit.vue` 中引入并挂载报关信息面板

- [x] Task 4: 前端类型检查
  - [x] Task 4.1: 运行 `npm run typecheck` 验证

# Task Dependencies

- Task 2 依赖 Task 1（需要后端 API 先完成）
- Task 3 依赖 Task 2（需要前端 API 方法）
- Task 4 依赖 Task 3
