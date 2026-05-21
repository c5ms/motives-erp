# Tasks

## 后端任务

- [x] Task 1: 重命名 Service 方法
  - [x] Task 1.1: 将 `getMaterialDeclarationElements` 重命名为 `listMaterials`，返回 `List<MaterialDto>`
  - [x] Task 1.2: 将 `updateMaterialDeclarationElements` 重命名为 `updateMaterialCustomsInfo`

- [x] Task 2: 重命名 Controller 端点
  - [x] Task 2.1: 将 `getMaterialDeclarationElements` 端点重命名为 `listMaterials`
  - [x] Task 2.2: 将 `updateMaterialDeclarationElements` 端点重命名为 `updateMaterialCustomsInfo`

- [x] Task 3: 创建新的 Command
  - [x] Task 3.1: 创建 `UpdateMaterialCustomsCommand.java`，包含 materialId、hsCode、gdsModelDesc、customsUnit、domesticSource

- [x] Task 4: 清理无用代码
  - [x] Task 4.1: 删除 `getStyleDeclarationElements` 和 `updateStyleDeclarationElements` 相关代码（成衣待定）
  - [x] Task 4.2: 删除 `FillDeclarationElementCommand.java`（如果只用于此场景）→ 保留，被 ShipmentOrderService 使用
  - [x] Task 4.3: 删除 `MissingDeclarationElementDto.java`（如果只用于此场景）→ 保留，被 ShipmentOrderService 使用
  - [x] Task 4.4: 清理 MaterialConverter 和 StyleConverter 中的 `toMissingDeclarationElementDto` 方法 → 保留，被其他方法使用

- [x] Task 5: 后端编译验证
  - [x] Task 5.1: 运行 `./mvnw compile` 验证编译通过

## 前端任务

- [x] Task 6: 重命名前端 API 方法
  - [x] Task 6.1: 将 `getMaterialDeclarationElements` 重命名为 `listMaterials`
  - [x] Task 6.2: 将 `updateMaterialDeclarationElements` 重命名为 `updateMaterialCustomsInfo`
  - [x] Task 6.3: 删除 `getStyleDeclarationElements` 和 `updateStyleDeclarationElements` 方法

- [x] Task 7: 修改物料报关信息面板组件
  - [x] Task 7.1: 调整数据结构，使用 MaterialDto 替代 MissingDeclarationElementDto
  - [x] Task 7.2: 更新保存逻辑，调用 `updateMaterialCustomsInfo` 接口

- [x] Task 8: 清理前端无用代码
  - [x] Task 8.1: 删除 `CustomsAcceptanceStyleElements.vue` 组件
  - [x] Task 8.2: 清理 `CustomsAcceptanceEdit.vue` 中成衣面板的引用
  - [x] Task 8.3: 删除 `MissingDeclarationElementDto.ts` → 保留，被 ShipmentOrderElements.vue 使用
  - [x] Task 8.4: 删除 `FillDeclarationElementCommand.ts` → 保留，被 ShipmentOrderElements.vue 使用

- [x] Task 9: 前端类型检查
  - [x] Task 9.1: 运行 `npm run typecheck` 验证

# Task Dependencies

- Task 2 依赖 Task 1
- Task 4 依赖 Task 1、Task 2、Task 3
- Task 5 依赖 Task 1、Task 2、Task 3、Task 4
- Task 7 依赖 Task 6
- Task 8 依赖 Task 7
- Task 9 依赖 Task 8
