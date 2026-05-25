# Tasks

## 后端任务

- [x] Task 1: 新增物料申报要素独立接口
  - [x] Task 1.1: 在 `CustomsAcceptanceService.java` 新增 `getMaterialDeclarationElements(Long acceptanceId)` 方法
  - [x] Task 1.2: 在 `CustomsAcceptanceService.java` 新增 `updateMaterialDeclarationElements(Long acceptanceId, List<FillDeclarationElementCommand> commands)` 方法
  - [x] Task 1.3: 在 `CustomsAcceptanceController.java` 新增 `getMaterialDeclarationElements` 端点
  - [x] Task 1.4: 在 `CustomsAcceptanceController.java` 新增 `updateMaterialDeclarationElements` 端点

- [x] Task 2: 新增成衣申报要素独立接口
  - [x] Task 2.1: 在 `CustomsAcceptanceService.java` 新增 `getStyleDeclarationElements(Long acceptanceId)` 方法
  - [x] Task 2.2: 在 `CustomsAcceptanceService.java` 新增 `updateStyleDeclarationElements(Long acceptanceId, List<FillDeclarationElementCommand> commands)` 方法
  - [x] Task 2.3: 在 `CustomsAcceptanceController.java` 新增 `getStyleDeclarationElements` 端点
  - [x] Task 2.4: 在 `CustomsAcceptanceController.java` 新增 `updateStyleDeclarationElements` 端点

- [x] Task 3: MaterialShipment 报关属性标记过时
  - [x] Task 3.1: 在 `MaterialShipment.java` 的 `hsCode`、`brand`、`inlandOrigin` 属性添加 `@Deprecated` 注解
  - [x] Task 3.2: 在 `MaterialShipmentDto.java` 对应属性添加 `@Deprecated` 注解
  - [x] Task 3.3: 修改 `MaterialShipmentConverter.java`，DTO 转换时从 Material 主数据获取报关信息

- [x] Task 4: 后端编译验证
  - [x] Task 4.1: 运行 `./mvnw compile` 验证编译通过

## 前端任务

- [x] Task 5: 新增前端 API 方法
  - [x] Task 5.1: 在 `customsAcceptanceApi.ts` 新增 `getMaterialDeclarationElements` 方法
  - [x] Task 5.2: 在 `customsAcceptanceApi.ts` 新增 `updateMaterialDeclarationElements` 方法
  - [x] Task 5.3: 在 `customsAcceptanceApi.ts` 新增 `getStyleDeclarationElements` 方法
  - [x] Task 5.4: 在 `customsAcceptanceApi.ts` 新增 `updateStyleDeclarationElements` 方法

- [x] Task 6: 创建物料申报要素面板组件
  - [x] Task 6.1: 创建 `CustomsAcceptanceMaterialElements.vue` 组件
  - [x] Task 6.2: 实现物料申报要素列表展示
  - [x] Task 6.3: 实现行编辑模式（复用 `useArrayEditor` + `RichCellEditor`）
  - [x] Task 6.4: 实现保存逻辑，调用 `updateMaterialDeclarationElements` 接口

- [x] Task 7: 创建成衣申报要素面板组件
  - [x] Task 7.1: 创建 `CustomsAcceptanceStyleElements.vue` 组件
  - [x] Task 7.2: 实现款式申报要素列表展示
  - [x] Task 7.3: 实现行编辑模式
  - [x] Task 7.4: 实现保存逻辑，调用 `updateStyleDeclarationElements` 接口

- [x] Task 8: 修改报关受理详情页
  - [x] Task 8.1: 在 `CustomsAcceptanceEdit.vue` 中根据 `goodType` 条件渲染物料/成衣申报要素面板
  - [x] Task 8.2: 移除旧的 `CustomsAcceptanceElements.vue` 组件引用

- [x] Task 9: 前端类型检查
  - [x] Task 9.1: 运行 `npm run typecheck` 验证

# Task Dependencies

- Task 2 可与 Task 1 并行
- Task 3 可与 Task 1、Task 2 并行
- Task 4 依赖 Task 1、Task 2、Task 3
- Task 5 依赖 Task 1、Task 2（需要后端 API 先完成）
- Task 6 依赖 Task 5
- Task 7 可与 Task 6 并行
- Task 8 依赖 Task 6、Task 7
- Task 9 依赖 Task 8
