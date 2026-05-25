# Checklist

## 后端检查

- [x] 物料申报要素查询接口实现正确，返回物料主数据的申报信息
- [x] 物料申报要素更新接口实现正确，更新到物料主数据
- [x] 成衣申报要素查询接口实现正确，返回款式主数据的申报信息
- [x] 成衣申报要素更新接口实现正确，更新到款式主数据
- [x] MaterialShipment 的 hsCode、brand、inlandOrigin 属性已标记 @Deprecated
- [x] MaterialShipmentDto 对应属性已标记 @Deprecated
- [x] MaterialShipmentConverter 从 Material 主数据获取报关信息
- [x] 后端编译通过（`./mvnw compile`）

## 前端检查

- [x] customsAcceptanceApi.ts 新增四个 API 方法
- [x] CustomsAcceptanceMaterialElements.vue 组件实现正确
- [x] CustomsAcceptanceStyleElements.vue 组件实现正确
- [x] CustomsAcceptanceEdit.vue 根据 goodType 条件渲染对应面板
- [x] 旧的 CustomsAcceptanceElements.vue 组件已移除引用
- [x] 前端类型检查通过（`npm run typecheck`）

## 功能检查

- [x] 物料类型报关受理显示物料申报要素面板
- [x] 成衣类型报关受理显示成衣申报要素面板
- [x] 物料申报要素编辑保存后更新到物料主数据
- [x] 成衣申报要素编辑保存后更新到款式主数据
- [x] 物料出运列表显示的申报信息来自物料主数据
