# Checklist

## 后端检查

- [x] `listMaterials` 方法返回 `List<MaterialDto>`
- [x] `updateMaterialCustomsInfo` 方法正确更新物料报关信息
- [x] `UpdateMaterialCustomsCommand` 创建完成
- [x] 无用的 `getStyleDeclarationElements` 和 `updateStyleDeclarationElements` 已删除
- [x] 无用的 `FillDeclarationElementCommand` 保留（被 ShipmentOrderService 使用）
- [x] 无用的 `MissingDeclarationElementDto` 保留（被 ShipmentOrderService 使用）
- [x] MaterialConverter 和 StyleConverter 中的无用方法保留（被其他方法使用）
- [x] 后端编译通过（`./mvnw compile`）

## 前端检查

- [x] `customsAcceptanceApi.ts` 方法已重命名
- [x] `CustomsAcceptanceMaterialElements.vue` 使用 MaterialDto
- [x] 无用的 `CustomsAcceptanceStyleElements.vue` 已删除
- [x] 无用的 `MissingDeclarationElementDto.ts` 保留（被 ShipmentOrderElements.vue 使用）
- [x] 无用的 `FillDeclarationElementCommand.ts` 保留（被 ShipmentOrderElements.vue 使用）
- [x] 前端类型检查通过（`npm run typecheck`）

## 功能检查

- [x] 物料列表正确显示
- [x] 报关信息保存后更新到物料主数据
- [x] 更新时间正确记录
