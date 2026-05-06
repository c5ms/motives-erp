# Tasks

## 任务 1：修改后端实体字段（3 个文件）

- [x] 修改 MaterialRegisterOrderItem.java
  - [x] 字段名：`order` → `materialRegisterOrder`
  - [x] @JoinColumn：检查是否需要修改
  - [x] 检查方法内引用：`this.order` → `this.materialRegisterOrder`

- [x] 修改 MaterialRequestItem.java
  - [x] 字段名：`plan` → `materialRequest`
  - [x] @JoinColumn：检查是否需要修改
  - [x] 检查方法内引用：`this.plan` → `this.materialRequest`

- [x] 修改 ProductionMaterialRequestItem.java
  - [x] 字段名：`request` → `productionMaterialRequest`
  - [x] @JoinColumn：检查是否需要修改
  - [x] 检查方法内引用：`this.request` → `this.productionMaterialRequest`

## 任务 2：创建数据库迁移脚本（如需要）

- [x] 检查 @JoinColumn 是否需要修改
- [x] 如需要，创建迁移脚本（不需要，数据库列名未修改）

## 任务 3：修改后端 DTO

- [x] 搜索 MaterialRegisterOrderItem 相关 DTO
  - [x] 修改字段名：`orderId` → `materialRegisterOrderId`（DTO中不存在）
  - [x] 修改字段名：`orderNo` → `materialRegisterOrderNo`（DTO中不存在）
  
- [x] 搜索 MaterialRequestItem 相关 DTO
  - [x] 修改字段名：`planId` → `materialRequestId`
  - [x] 修改字段名：`planNo` → `materialRequestNo`（DTO中不存在）
  
- [x] 搜索 ProductionMaterialRequestItem 相关 DTO
  - [x] 修改字段名：`requestId` → `productionMaterialRequestId`（DTO中不存在）
  - [x] 修改字段名：`requestNo` → `productionMaterialRequestNo`（DTO中不存在）

## 任务 4：修改后端 Converter

- [x] 搜索 MaterialRegisterOrderItem 相关 Converter
  - [x] 修改映射关系：`order` → `materialRegisterOrder`
  
- [x] 搜索 MaterialRequestItem 相关 Converter
  - [x] 修改映射关系：`plan` → `materialRequest`
  
- [x] 搜索 ProductionMaterialRequestItem 相关 Converter
  - [x] 修改映射关系：`request` → `productionMaterialRequest`

## 任务 5：修改后端 Service/Manager

- [x] 搜索所有 `.getOrder()` 调用（MaterialRegisterOrder 类型）
  - [x] 替换为 `.getMaterialRegisterOrder()`（未找到需要修改的调用）
  
- [x] 搜索所有 `.setOrder(` 调用（MaterialRegisterOrder 类型）
  - [x] 替换为 `.setMaterialRegisterOrder(`（未找到需要修改的调用）
  
- [x] 搜索所有 `.getPlan()` 调用（MaterialRequest 类型）
  - [x] 替换为 `.getMaterialRequest()`（未找到需要修改的调用）
  
- [x] 搜索所有 `.setPlan(` 调用（MaterialRequest 类型）
  - [x] 替换为 `.setMaterialRequest(`（未找到需要修改的调用）
  
- [x] 搜索所有 `.getRequest()` 调用（ProductionMaterialRequest 类型）
  - [x] 替换为 `.getProductionMaterialRequest()`（未找到需要修改的调用）
  
- [x] 搜索所有 `.setRequest(` 调用（ProductionMaterialRequest 类型）
  - [x] 替换为 `.setProductionMaterialRequest(`（已修改1处）

## 任务 6：修改前端 TypeScript

- [x] 搜索 MaterialRegisterOrderItem 相关 TypeScript 文件
  - [x] 修改字段名：`orderId` → `materialRegisterOrderId`（新增字段）
  - [x] 修改字段名：`orderNo` → `materialRegisterOrderNo`（新增字段）
  
- [x] 搜索 MaterialRequestItem 相关 TypeScript 文件
  - [x] 修改字段名：`planId` → `materialRequestId`
  - [x] 修改字段名：`planNo` → `materialRequestNo`（新增字段）
  
- [x] 搜索 ProductionMaterialRequestItem 相关 TypeScript 文件
  - [x] 修改字段名：`requestId` → `productionMaterialRequestId`（新增字段）
  - [x] 修改字段名：`requestNo` → `productionMaterialRequestNo`（新增字段）

## 任务 7：修改前端 Vue 组件

- [x] 搜索所有 `.order` 引用（MaterialRegisterOrder 类型）
  - [x] 替换为 `.materialRegisterOrder`（未找到需要修改的引用）
  
- [x] 搜索所有 `.plan` 引用（MaterialRequest 类型）
  - [x] 替换为 `.materialRequest`（未找到需要修改的引用）
  
- [x] 搜索所有 `.request` 引用（ProductionMaterialRequest 类型）
  - [x] 替换为 `.productionMaterialRequest`（已修改 MaterialScheduler.vue 和 MaterialRequestSchedules.vue）
  
- [x] 检查 el-table prop 属性
  - [x] 确保 prop 属性与新的字段名一致（已修改父组件传递方式）

## 任务 8：验证

- [x] 后端编译：`./mvnw clean compile`
- [x] 后端测试：`./mvnw test`
- [x] 前端类型检查：`npm run typecheck`
- [x] 前端构建：`npm run build`

# Task Dependencies

- 任务 2 依赖任务 1
- 任务 3 依赖任务 1
- 任务 4 依赖任务 3
- 任务 5 依赖任务 1
- 任务 6 依赖任务 3
- 任务 7 依赖任务 6
- 任务 8 依赖所有其他任务
