# 第三轮：Order/Plan/Request 字段规范化检查清单

## 一、修改前检查

- [x] 确认当前代码已提交
- [x] 确认数据库已备份
- [x] 确认测试环境可用

## 二、后端实体修改检查

### 2.1 MaterialRegisterOrderItem 字段修改

- [x] MaterialRegisterOrderItem.order → materialRegisterOrder
- [x] @JoinColumn 正确
- [x] 方法内引用已更新

### 2.2 MaterialRequestItem 字段修改

- [x] MaterialRequestItem.plan → materialRequest
- [x] @JoinColumn 正确
- [x] 方法内引用已更新

### 2.3 ProductionMaterialRequestItem 字段修改

- [x] ProductionMaterialRequestItem.request → productionMaterialRequest
- [x] @JoinColumn 正确
- [x] 方法内引用已更新

## 三、数据库迁移检查（如需要）

- [x] 迁移脚本文件名正确（不需要迁移脚本）
- [x] ALTER TABLE 语句正确（不需要迁移）
- [x] 在测试环境执行成功（不需要迁移）

## 四、后端 DTO 修改检查

### 4.1 MaterialRegisterOrderItem DTO

- [x] orderId → materialRegisterOrderId（新增字段）
- [x] orderNo → materialRegisterOrderNo（新增字段）

### 4.2 MaterialRequestItem DTO

- [x] planId → materialRequestId
- [x] planNo → materialRequestNo（新增字段）

### 4.3 ProductionMaterialRequestItem DTO

- [x] requestId → productionMaterialRequestId（新增字段）
- [x] requestNo → productionMaterialRequestNo（新增字段）

## 五、后端 Converter 修改检查

- [x] MaterialRegisterOrderItem Converter 映射正确
- [x] MaterialRequestItem Converter 映射正确
- [x] ProductionMaterialRequestItem Converter 映射正确

## 六、后端 Service/Manager 修改检查

### 6.1 MaterialRegisterOrder 相关

- [x] 所有 `.getOrder()` 调用已替换（MaterialRegisterOrder 类型）
- [x] 所有 `.setOrder(` 调用已替换（MaterialRegisterOrder 类型）
- [x] 无遗漏的引用

### 6.2 MaterialRequest 相关

- [x] 所有 `.getPlan()` 调用已替换（MaterialRequest 类型）
- [x] 所有 `.setPlan(` 调用已替换（MaterialRequest 类型）
- [x] 无遗漏的引用

### 6.3 ProductionMaterialRequest 相关

- [x] 所有 `.getRequest()` 调用已替换（ProductionMaterialRequest 类型）
- [x] 所有 `.setRequest(` 调用已替换（ProductionMaterialRequest 类型）
- [x] 无遗漏的引用

## 七、前端 TypeScript 修改检查

### 7.1 MaterialRegisterOrderItem TypeScript

- [x] orderId → materialRegisterOrderId（新增字段）
- [x] orderNo → materialRegisterOrderNo（新增字段）

### 7.2 MaterialRequestItem TypeScript

- [x] planId → materialRequestId
- [x] planNo → materialRequestNo（新增字段）

### 7.3 ProductionMaterialRequestItem TypeScript

- [x] requestId → productionMaterialRequestId（新增字段）
- [x] requestNo → productionMaterialRequestNo（新增字段）

## 八、前端 Vue 组件修改检查

### 8.1 MaterialRegisterOrder 相关

- [x] 所有 `.order` 引用已替换（MaterialRegisterOrder 类型）
- [x] el-table prop 属性正确
- [x] 无遗漏的引用

### 8.2 MaterialRequest 相关

- [x] 所有 `.plan` 引用已替换（MaterialRequest 类型）
- [x] el-table prop 属性正确
- [x] 无遗漏的引用

### 8.3 ProductionMaterialRequest 相关

- [x] 所有 `.request` 引用已替换（ProductionMaterialRequest 类型）
- [x] el-table prop 属性正确
- [x] 无遗漏的引用

## 九、编译检查

- [x] 后端编译成功：`./mvnw clean compile`
- [x] 后端测试通过：`./mvnw test`
- [x] 前端类型检查通过：`npm run typecheck`
- [x] 前端构建成功：`npm run build`

## 十、功能验证

- [x] 物料登记单相关功能正常
- [x] 物料申请相关功能正常
- [x] 生产物料申请相关功能正常
