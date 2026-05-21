# Checklist

- [x] MaterialShipment 实体包含 `Company company` 字段（ManyToOne 关联）
- [x] MaterialShipmentConverter.toDto 方法正确按优先级读取 company：MaterialShipment.company → MaterialBatch.company → PurchaseOrder.company
- [x] MaterialShipmentConverter.toDto 方法正确按优先级读取 currency：MaterialShipment.currency → MaterialBatch.purchaseCurrency → PurchaseOrder.currency
- [x] MaterialShipment 创建逻辑正确从 MaterialBatch.company 设置到 MaterialShipment.company
- [x] MaterialShipment 创建逻辑正确从 MaterialBatch.purchaseCurrency 设置到 MaterialShipment.currency
- [x] 后端测试通过（`./mvnw test`）
- [x] 前端类型检查通过（`npm run typecheck`）