# MaterialPurchaseOrder → PurchaseRequest 重构计划

## 一、重命名映射表

### 1.1 类型/类名映射

| 原名称                                 | 新名称                           | 类型         | 影响范围   |
| ----------------------------------- | ----------------------------- | ---------- | ------ |
| MaterialPurchaseOrder               | PurchaseRequest               | 实体         | 领域层    |
| MaterialPurchaseOrderItem           | PurchaseRequestItem           | 实体         | 领域层    |
| MaterialPurchaseOrderRepository     | PurchaseRequestRepository     | Repository | 领域层    |
| MaterialPurchaseOrderItemRepository | PurchaseRequestItemRepository | Repository | 领域层    |
| MaterialPurchaseOrderStatus         | PurchaseRequestStatus         | 枚举         | 领域层    |
| MaterialPurchaseOrderService        | PurchaseRequestService        | Service    | 应用层/前端 |
| MaterialPurchaseOrderController     | PurchaseRequestController     | Controller | 应用层    |
| MaterialPurchaseOrderConverter      | PurchaseRequestConverter      | Converter  | 应用层    |
| MaterialPurchaseOrderDto            | PurchaseRequestDto            | DTO        | 应用层/前端 |
| MaterialPurchaseOrderItemDto        | PurchaseRequestItemDto        | DTO        | 应用层/前端 |
| MaterialPurchaseOrderVo             | PurchaseRequestVo             | VO         | 应用层    |
| MaterialPurchaseOrderQuery          | PurchaseRequestQuery          | Query      | 应用层/前端 |

### 1.2 字段名映射

| 原字段                     | 新字段                 | 出现位置                        | 说明     |
| ----------------------- | ------------------- | --------------------------- | ------ |
| `purchaseOrder`         | `purchaseRequest`   | MaterialPurchaseSchedule    | 领域实体关联 |
| `purchaseOrder`         | `purchaseRequest`   | StockTransaction            | 领域实体关联 |
| `purchaseOrder`         | `purchaseRequest`   | MaterialPurchaseScheduleDto | 前后端DTO |
| `purchaseOrder`         | `purchaseRequest`   | MaterialRequestDto          | 前后端DTO |
| `purchaseOrder`         | `purchaseRequest`   | MaterialTransferScheduleDto | 前后端DTO |
| `purchaseOrderNo`       | `purchaseRequestNo` | MaterialRequestVo           | VO字段   |
| `materialPurchaseOrder` | `purchaseRequest`   | StockDto                    | 前端DTO  |
| `purchaseOrderId`       | `purchaseRequestId` | MaterialPurchaseScheduleVo  | VO字段   |
| `purchaseOrderId`       | `purchaseRequestId` | MaterialRequestVo           | VO字段   |

### 1.3 变量名映射

| 原变量名          | 新变量名            | 出现位置        | 说明                           |
| ------------- | --------------- | ----------- | ---------------------------- |
| `orderId`     | `requestId`     | API参数       | saveItem/deleteItem          |
| `order`       | `request`       | 组件props     | MaterialPurchaseOrderItems   |
| `order`       | `request`       | Service方法参数 | MaterialPurchaseOrderService |
| `orderDetail` | `requestDetail` | 组件内部变量      | MaterialPurchaseOrderLink    |
| `newOrder`    | `newRequest`    | 组件内部变量      | MaterialPurchaseOrderMgr     |

### 1.4 API路径映射

| 原API                                        | 新API                                    | 说明   |
| ------------------------------------------- | --------------------------------------- | ---- |
| `materialPurchaseOrder.query`               | `purchaseRequest.query`                 | 列表查询 |
| `materialPurchaseOrder.getById`             | `purchaseRequest.getById`               | ID查询 |
| `materialPurchaseOrder.getByNo`             | `purchaseRequest.getByNo`               | 编号查询 |
| `materialPurchaseOrder.save`                | `purchaseRequest.save`                  | 保存   |
| `materialPurchaseOrder.delete`              | `purchaseRequest.delete`                | 删除   |
| `materialPurchaseOrder.submit`              | `purchaseRequest.submit`                | 提交   |
| `materialPurchaseOrder.revoke`              | `purchaseRequest.revoke`                | 撤销   |
| `materialPurchaseOrder.saveItem?orderId=`   | `purchaseRequest.saveItem?requestId=`   | 保存条目 |
| `materialPurchaseOrder.deleteItem?orderId=` | `purchaseRequest.deleteItem?requestId=` | 删除条目 |

### 1.5 组件引用映射

| 原组件名                            | 新组件名                     | 说明    |
| ------------------------------- | ------------------------ | ----- |
| `material-purchase-order-mgr`   | `purchase-request-mgr`   | 列表页   |
| `material-purchase-order-edit`  | `purchase-request-edit`  | 详情页   |
| `material-purchase-order-items` | `purchase-request-items` | 条目组件  |
| `material-purchase-order-link`  | `purchase-request-link`  | 链接组件  |
| `material-purchase-order-cell`  | `purchase-request-cell`  | 单元格组件 |

***

## 二、执行策略

### 2.1 后端：全自动执行 ✅

| 维度    | 评估    | 说明                |
| ----- | ----- | ----------------- |
| 类型安全  | 🟢 强  | Java强类型，编译器捕获所有错误 |
| IDE重构 | 🟢 可靠 | 类名/字段名重构自动更新引用    |
| 验证方式  | 🟢 完善 | 编译 + 单元测试         |
| 整体风险  | 🟢 低  | 可全自动执行            |

**后端执行流程**：

```
领域层重构 → 编译验证 → 应用层重构 → 编译验证 → 测试验证 → 完成
```

### 2.2 前端：保守执行 ⚠️

| 维度       | 评估   | 说明                    |
| -------- | ---- | --------------------- |
| 类型安全     | 🟡 弱 | TypeScript可选，运行时才发现错误 |
| 变量名冲突    | 🔴 高 | `order` 变量名太通用，易误伤    |
| 模板绑定     | 🔴 高 | Vue模板字段绑定容易遗漏         |
| Props一致性 | 🔴 高 | 父子组件传递需手动检查           |
| 整体风险     | 🟡 中 | 需保守执行                 |

**前端执行流程**：

```
文件重命名（自动） → 类型检查 → 变量名修改（手动） → 运行时验证
```

***

## 三、后端文件操作清单（自动执行）

### 3.1 领域层

| 操作  | 文件路径                                                                                                    | 说明                                         |
| --- | ------------------------------------------------------------------------------------------------------- | ------------------------------------------ |
| 重命名 | `domain/material/order/MaterialPurchaseOrder.java` → `PurchaseRequest.java`                             | 聚合根                                        |
| 重命名 | `domain/material/order/MaterialPurchaseOrderItem.java` → `PurchaseRequestItem.java`                     | 实体                                         |
| 重命名 | `domain/material/order/MaterialPurchaseOrderRepository.java` → `PurchaseRequestRepository.java`         | Repository                                 |
| 重命名 | `domain/material/order/MaterialPurchaseOrderItemRepository.java` → `PurchaseRequestItemRepository.java` | Repository                                 |
| 重命名 | `domain/material/order/MaterialPurchaseOrderStatus.java` → `PurchaseRequestStatus.java`                 | 枚举                                         |
| 修改  | `domain/material/purchase/MaterialPurchaseSchedule.java`                                                | 字段 `purchaseOrder` → `purchaseRequest`     |
| 修改  | `domain/material/purchase/MaterialPurchaseScheduleRepository.java`                                      | 方法名、JPQL更新                                 |
| 修改  | `domain/inventory/stock/Stock.java`                                                                     | 字段 `purchaseOrderId` → `purchaseRequestId` |
| 修改  | `domain/inventory/transaction/StockTransaction.java`                                                    | 字段 `purchaseOrder` → `purchaseRequest`     |

### 3.2 应用层

| 操作  | 文件路径                                                                                             | 说明                                             |
| --- | ------------------------------------------------------------------------------------------------ | ---------------------------------------------- |
| 重命名 | `application/controller/MaterialPurchaseOrderController.java` → `PurchaseRequestController.java` | Controller                                     |
| 重命名 | `application/service/MaterialPurchaseOrderService.java` → `PurchaseRequestService.java`          | Service                                        |
| 重命名 | `application/converter/MaterialPurchaseOrderConverter.java` → `PurchaseRequestConverter.java`    | Converter                                      |
| 重命名 | `application/model/dto/MaterialPurchaseOrderDto.java` → `PurchaseRequestDto.java`                | DTO                                            |
| 重命名 | `application/model/dto/MaterialPurchaseOrderItemDto.java` → `PurchaseRequestItemDto.java`        | DTO                                            |
| 重命名 | `application/model/vo/MaterialPurchaseOrderVo.java` → `PurchaseRequestVo.java`                   | VO                                             |
| 重命名 | `application/model/query/MaterialPurchaseOrderQuery.java` → `PurchaseRequestQuery.java`          | Query                                          |
| 修改  | `application/model/dto/MaterialPurchaseScheduleDto.java`                                         | 字段 `purchaseOrder` → `purchaseRequest`         |
| 修改  | `application/model/dto/MaterialTransferScheduleDto.java`                                         | 字段 `purchaseOrder` → `purchaseRequest`         |
| 修改  | `application/model/dto/MaterialRequestDto.java`                                                  | 字段 `purchaseOrder` → `purchaseRequest`         |
| 修改  | `application/model/dto/StockDto.java`                                                            | 字段 `materialPurchaseOrder` → `purchaseRequest` |
| 修改  | `application/model/vo/MaterialPurchaseScheduleVo.java`                                           | 字段 `purchaseOrderId` → `purchaseRequestId`     |
| 修改  | `application/model/vo/MaterialRequestVo.java`                                                    | 字段更新                                           |
| 修改  | `application/converter/MaterialPurchaseScheduleConverter.java`                                   | 字段映射更新                                         |
| 修改  | `application/converter/MaterialTransferScheduleConverter.java`                                   | 字段映射更新                                         |
| 修改  | `application/manager/MaterialCalculator.java`                                                    | 引用更新                                           |

***

## 四、前端文件操作清单（保守执行）

### 4.1 文件重命名（自动执行）

| 操作  | 文件路径                                                                               | 说明      |
| --- | ---------------------------------------------------------------------------------- | ------- |
| 重命名 | `api/materialPurchaseOrderApi.ts` → `purchaseRequestApi.ts`                        | API     |
| 重命名 | `model/dto/MaterialPurchaseOrderDto.ts` → `PurchaseRequestDto.ts`                  | DTO     |
| 重命名 | `model/dto/MaterialPurchaseOrderItemDto.ts` → `PurchaseRequestItemDto.ts`          | DTO     |
| 重命名 | `model/query/MaterialPurchaseOrderQuery.ts` → `PurchaseRequestQuery.ts`            | Query   |
| 重命名 | `service/MaterialPurchaseOrderService.ts` → `PurchaseRequestService.ts`            | Service |
| 重命名 | `view/manager/MaterialPurchaseOrderMgr.vue` → `PurchaseRequestMgr.vue`             | 列表页     |
| 重命名 | `view/domain/material/MaterialPurchaseOrderEdit.vue` → `PurchaseRequestEdit.vue`   | 详情页     |
| 重命名 | `view/domain/material/MaterialPurchaseOrderItems.vue` → `PurchaseRequestItems.vue` | 子组件     |
| 重命名 | `view/support/link/MaterialPurchaseOrderLink.vue` → `PurchaseRequestLink.vue`      | 链接组件    |
| 重命名 | `view/support/cell/MaterialPurchaseOrderCell.vue` → `PurchaseRequestCell.vue`      | 单元格组件   |

### 4.2 类型/接口更新（自动执行）

| 文件                                         | 修改内容                                                          |
| ------------------------------------------ | ------------------------------------------------------------- |
| `model/dto/PurchaseRequestDto.ts`          | 接口名 `MaterialPurchaseOrderDto` → `PurchaseRequestDto`         |
| `model/dto/PurchaseRequestItemDto.ts`      | 接口名 `MaterialPurchaseOrderItemDto` → `PurchaseRequestItemDto` |
| `model/query/PurchaseRequestQuery.ts`      | 接口名 `MaterialPurchaseOrderQuery` → `PurchaseRequestQuery`     |
| `model/dto/MaterialPurchaseScheduleDto.ts` | 字段 `purchaseOrder` → `purchaseRequest`                        |
| `model/dto/StockDto.ts`                    | 字段 `materialPurchaseOrder` → `purchaseRequest`                |
| `dictionary/SysDictionary.ts`              | 枚举引用更新                                                        |

### 4.3 变量名修改（手动执行，需逐文件检查）

| 文件                                      | 修改内容                                                                     | 风险点 |
| --------------------------------------- | ------------------------------------------------------------------------ | --- |
| `purchaseRequestApi.ts`                 | 变量 `materialPurchaseOrderApi` → `purchaseRequestApi`                     | 低   |
| `PurchaseRequestService.ts`             | 参数 `order` → `request`                                                   | 中   |
| `PurchaseRequestMgr.vue`                | 变量 `newOrder` → `newRequest`                                             | 中   |
| `PurchaseRequestItems.vue`              | Props `order` → `request`                                                | 高   |
| `PurchaseRequestCell.vue`               | Props `order` → `request`                                                | 高   |
| `PurchaseRequestLink.vue`               | 变量 `orderDetail` → `requestDetail`                                       | 中   |
| `PurchaseRequestEdit.vue`               | 所有 `order` 相关变量                                                          | 高   |
| `MaterialPurchaseContractSchedules.vue` | 字段绑定 `row.purchaseOrder` → `row.purchaseRequest`                         | 高   |
| `MaterialPurchaseScheduleMgr.vue`       | 字段绑定 `row.purchaseOrder` → `row.purchaseRequest`                         | 高   |
| `StockDetail.vue`                       | 字段绑定 `detail.data.materialPurchaseOrder` → `detail.data.purchaseRequest` | 高   |

### 4.4 路由配置更新（手动执行）

| 文件                      | 修改内容      |
| ----------------------- | --------- |
| `AppDescriptor.ts`      | 组件导入、路由路径 |
| `common/SystemPages.ts` | 页面配置      |

***

## 五、数据库变更

| 原表名/列名                                             | 新表名/列名                  | SQL                                                                                           |
| -------------------------------------------------- | ----------------------- | --------------------------------------------------------------------------------------------- |
| `material_purchase_order`                          | `purchase_request`      | `ALTER TABLE material_purchase_order RENAME TO purchase_request;`                             |
| `material_purchase_order_item`                     | `purchase_request_item` | `ALTER TABLE material_purchase_order_item RENAME TO purchase_request_item;`                   |
| `purchase_order_id` (material\_purchase\_schedule) | `purchase_request_id`   | `ALTER TABLE material_purchase_schedule CHANGE purchase_order_id purchase_request_id BIGINT;` |
| `purchase_order_id` (stock)                        | `purchase_request_id`   | `ALTER TABLE stock CHANGE purchase_order_id purchase_request_id BIGINT;`                      |
| `order_id` (purchase\_request\_item)               | `request_id`            | `ALTER TABLE purchase_request_item CHANGE order_id request_id BIGINT;`                        |

***

## 六、执行步骤

### 阶段一：后端领域层重构（自动）

1. 重命名枚举 `MaterialPurchaseOrderStatus` → `PurchaseRequestStatus`
2. 重命名实体 `MaterialPurchaseOrder` → `PurchaseRequest`
3. 重命名实体 `MaterialPurchaseOrderItem` → `PurchaseRequestItem`
4. 更新 `MaterialPurchaseOrderItem` 中字段 `order` → `request`
5. 重命名 Repository 文件和接口名
6. 更新 `MaterialPurchaseSchedule.purchaseOrder` → `purchaseRequest`
7. 更新 `StockTransaction.purchaseOrder` → `purchaseRequest`
8. 更新 `Stock.purchaseOrderId` → `purchaseRequestId`
9. 更新 Repository 方法名和 JPQL
10. **编译验证**

### 阶段二：后端应用层重构（自动）

1. 重命名 DTO/VO/Query 文件和类名
2. 更新 DTO 中的字段名
3. 重命名 Converter 文件，更新 MapStruct 映射
4. 重命名 Service 文件，更新方法参数名
5. 重命名 Controller 文件，更新 API 路径
6. 更新所有引用类的 import
7. **编译验证 + 测试验证**

### 阶段三：前端文件重命名（自动）

1. 重命名 API/DTO/Query/Service 文件
2. 重命名 Vue 组件文件
3. 更新接口名和类型引用
4. 更新 DTO 字段名
5. **类型检查验证**

### 阶段四：前端变量名修改（手动，逐文件检查）

1. 更新 API 变量名和路径
2. 更新 Service 参数名
3. 更新组件 Props 定义
4. 更新模板中的字段绑定
5. 更新 Script 中的变量名
6. 更新路由配置
7. **运行时验证**

***

## 七、验证清单

### 后端验证

* [ ] 领域层编译通过

* [ ] 应用层编译通过

* [ ] 单元测试通过

* [ ] API 路径正确

### 前端验证

* [ ] 类型检查通过

* [ ] 页面加载正常

* [ ] 列表页功能正常

* [ ] 详情页功能正常

* [ ] 保存/提交/撤销功能正常

* [ ] 关联页面显示正常

***

## 八、风险控制

### 后端风险控制

| 控制点    | 方式   |
| ------ | ---- |
| 编译错误   | 自动捕获 |
| 类型错误   | 自动捕获 |
| JPQL错误 | 测试验证 |
| 业务逻辑   | 测试验证 |

### 前端风险控制

| 控制点      | 方式          |
| -------- | ----------- |
| 类型错误     | typecheck验证 |
| 变量遗漏     | 逐文件检查       |
| Props不一致 | 手动检查        |
| 运行时错误    | 功能测试        |

