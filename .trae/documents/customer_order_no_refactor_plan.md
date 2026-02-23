# CustomerOrderNo 整改计划

## 背景
根据最新的领域知识，PO 这个词是可以用的，代表外贸的客户订单。因此需要将代码库中所有类似 `customerOrderNo` 的用法改为 `po` / `poItem` 这种形式。

## 整改范围
通过搜索，共发现 64 处需要修改的地方，分布在后端 Java 文件和前端 TypeScript/Vue 文件中。

## 整改计划

### 1. 后端 Java 文件修改

#### 1.1 实体类修改

##### [ ] 修改 BulkOrder.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/order/BulkOrder.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`，将 `customerOrderItemNo` 字段改为 `poItem`
- **Success Criteria**: 字段名修改完成，相关的 getter/setter 方法也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomCustomerOrderNo.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/material/BulkBomCustomerOrderNo.java`
- **修改内容**: 将类名改为 `BulkBomPo`，将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 类名和字段名修改完成，相关的 getter/setter 方法也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBom.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/material/BulkBom.java`
- **修改内容**: 将 `customerOrderNos` 字段改为 `pos`，修改相关的方法和逻辑
- **Success Criteria**: 字段名修改完成，相关的方法也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomSku.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/material/BulkBomSku.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 字段名修改完成，相关的 getter/setter 方法也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

#### 1.2 DTO/VO 类修改

##### [ ] 修改 BulkOrderDto.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/BulkOrderDto.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`，将 `customerOrderItemNo` 字段改为 `poItem`
- **Success Criteria**: 字段名修改完成，相关的注释也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkOrderVo.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/vo/BulkOrderVo.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`，将 `customerOrderItemNo` 字段改为 `poItem`
- **Success Criteria**: 字段名修改完成，相关的注释也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomDto.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/BulkBomDto.java`
- **修改内容**: 将 `customerOrderNos` 字段改为 `pos`
- **Success Criteria**: 字段名修改完成，相关的注释也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomCustomerOrderNoDto.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/BulkBomCustomerOrderNoDto.java`
- **修改内容**: 将类名改为 `BulkBomPoDto`，将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 类名和字段名修改完成，相关的注释也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkPlanSkuDto.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/BulkPlanSkuDto.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 字段名修改完成，相关的注释也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

#### 1.3 查询类修改

##### [ ] 修改 BulkOrderQuery.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/model/query/BulkOrderQuery.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 字段名修改完成，相关的注释也需要同步修改
- **Test Requirements**: 确保编译通过，相关功能正常运行

#### 1.4 服务类修改

##### [ ] 修改 BulkOrderService.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/BulkOrderService.java`
- **修改内容**: 将 `query.getCustomerOrderNo()` 改为 `query.getPo()`，将 `BulkOrder.Fields.customerOrderNo` 改为 `BulkOrder.Fields.po`
- **Success Criteria**: 代码修改完成，相关的查询逻辑正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 DefaultProductionContractGenerator.java
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/support/DefaultProductionContractGenerator.java`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`，将 `bulkOrder.getCustomerOrderNo()` 改为 `bulkOrder.getPo()`
- **Success Criteria**: 代码修改完成，相关的生成逻辑正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

#### 1.5 模板文件修改

##### [ ] 修改 production-contract.html
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/resources/templates/production/production-contract.html`
- **修改内容**: 将 `itemView.customerOrderNo` 改为 `itemView.po`
- **Success Criteria**: 模板修改完成，相关的渲染逻辑正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

### 2. 前端 TypeScript/Vue 文件修改

#### 2.1 DTO/VO/Query 类修改

##### [ ] 修改 BulkOrderDto.ts
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/dto/BulkOrderDto.ts`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`，将 `customerOrderItemNo` 字段改为 `poItem`
- **Success Criteria**: 字段名修改完成
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomDto.ts
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/dto/BulkBomDto.ts`
- **修改内容**: 将 `customerOrderNos` 字段改为 `pos`
- **Success Criteria**: 字段名修改完成
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomCustomerOrderNoDto.ts
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/dto/BulkBomCustomerOrderNoDto.ts`
- **修改内容**: 将类名改为 `BulkBomPoDto.ts`，将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 类名和字段名修改完成
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomSkuDto.ts
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/dto/BulkBomSkuDto.ts`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 字段名修改完成
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkOrderVo.ts
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/vo/BulkOrderVo.ts`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`，将 `customerOrderItemNo` 字段改为 `poItem`
- **Success Criteria**: 字段名修改完成
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkOrderQuery.ts
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/model/query/BulkOrderQuery.ts`
- **修改内容**: 将 `customerOrderNo` 字段改为 `po`
- **Success Criteria**: 字段名修改完成
- **Test Requirements**: 确保编译通过，相关功能正常运行

#### 2.2 Vue 组件修改

##### [ ] 修改 BulkOrderEdit.vue
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/bulk/BulkOrderEdit.vue`
- **修改内容**: 将 `customerOrderNo` 改为 `po`，将标签文本 "客户单号" 改为 "PO号"
- **Success Criteria**: 组件修改完成，相关的表单功能正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkOrderMgr.vue
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/manager/BulkOrderMgr.vue`
- **修改内容**: 将 `customerOrderNo` 改为 `po`，将标签文本 "客户单号" 改为 "PO号"
- **Success Criteria**: 组件修改完成，相关的表格和表单功能正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改 BulkBomMgr.vue
- **文件路径**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/manager/BulkBomMgr.vue`
- **修改内容**: 将 `customerOrderNos` 改为 `pos`，将标签文本 "客户订单" 改为 "PO"
- **Success Criteria**: 组件修改完成，相关的表格功能正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

##### [ ] 修改其他 Vue 组件
- **文件路径**: 多个 Vue 组件文件，如 BulkBudgetOrders.vue, BulkBomEdit.vue, BulkBomGroup.vue 等
- **修改内容**: 将所有的 `customerOrderNo` 改为 `po`，将 `customerOrderItemNo` 改为 `poItem`，将相关的标签文本改为 "PO号" 或 "PO"
- **Success Criteria**: 所有组件修改完成，相关的功能正常运行
- **Test Requirements**: 确保编译通过，相关功能正常运行

## 整改步骤

1. **后端 Java 文件修改**
   - 按照上述列表，逐个修改后端 Java 文件
   - 每修改一个文件，确保编译通过

2. **前端 TypeScript/Vue 文件修改**
   - 按照上述列表，逐个修改前端 TypeScript 和 Vue 文件
   - 每修改一个文件，确保编译通过

3. **测试验证**
   - 运行后端服务，确保所有接口正常运行
   - 运行前端应用，确保所有页面和功能正常运行
   - 测试相关的业务流程，确保数据处理正确

## 预期结果

- 所有代码中的 `customerOrderNo` 都被改为 `po`
- 所有代码中的 `customerOrderItemNo` 都被改为 `poItem`
- 所有代码中的 `customerOrderNos` 都被改为 `pos`
- 所有相关的类名也被相应修改
- 前端界面中的标签文本也被相应修改
- 所有功能正常运行，没有因为修改而导致的错误
