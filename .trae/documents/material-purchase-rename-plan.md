# MaterialPurchase 相关类重命名计划

## 一、问题分析

### 1.1 遗漏的类

在之前的 `MaterialPurchaseContract → PurchaseOrder` 重构中，以下类未被处理：

| 类名                                 | 类型         | 表名                           | 用途         | 关联实体                           |
| ---------------------------------- | ---------- | ---------------------------- | ---------- | ------------------------------ |
| MaterialPurchaseFee                | Entity     | material\_purchase\_fee      | 大货订单采购费用   | BulkOrder                      |
| MaterialPurchaseFeeRepository      | Repository | -                            | Repository | MaterialPurchaseFee            |
| MaterialPurchasePurpose            | Enum       | -                            | 采购目的枚举     | -                              |
| MaterialPurchaseSchedule           | Entity     | material\_purchase\_schedule | 采购跟踪/进度    | MaterialRequest, PurchaseOrder |
| MaterialPurchaseScheduleRepository | Repository | -                            | Repository | MaterialPurchaseSchedule       |
| MaterialPurchaseScheduleStatus     | Enum       | -                            | 采购跟踪状态     | -                              |

### 1.2 业务定位分析

根据代码分析：

1. **MaterialPurchaseFee**（物料采购费用）

   * 关联：`BulkOrder`（大货订单）

   * 用途：记录大货订单的采购费用

   * 区别：与 `PurchaseOrderFee`（采购合同费用）是不同的实体

   * 表名：`material_purchase_fee`

2. **MaterialPurchaseSchedule**（物料采购跟踪）

   * 关联：`MaterialRequest`（大货采购申请）、`PurchaseOrder`（采购合同）

   * 用途：跟踪大货采购的进度和状态

   * 表名：`material_purchase_schedule`

3. **MaterialPurchasePurpose**（物料采购目的）

   * 用途：区分采购目的（BULK-大货采购、PREPARE-备料采购）

   * 使用场景：在采购跟踪、采购合同中使用

### 1.3 命名策略

根据之前的重构原则：

* `MaterialPurchaseContract` → `PurchaseOrder`（去掉 Material 前缀）

* `MaterialPurchaseOrder` → `PurchaseRequest`（去掉 Material 前缀）

**建议命名**：

* `MaterialPurchaseFee` → `PurchaseFee`（采购费用）

* `MaterialPurchaseSchedule` → `PurchaseSchedule`（采购跟踪）

* `MaterialPurchasePurpose` → `PurchasePurpose`（采购目的）

**理由**：

1. 保持命名一致性，去掉 `Material` 前缀
2. `Purchase` 已经表达了"采购"含义，`Material` 是冗余的
3. 与 `PurchaseOrder`、`PurchaseRequest` 命名风格一致

***

## 二、重命名映射表

### 2.1 领域层

| 原名称                                | 新名称                        | 类型         | 表名变更                                              |
| ---------------------------------- | -------------------------- | ---------- | ------------------------------------------------- |
| MaterialPurchaseFee                | PurchaseFee                | Entity     | material\_purchase\_fee → purchase\_fee           |
| MaterialPurchaseFeeRepository      | PurchaseFeeRepository      | Repository | -                                                 |
| MaterialPurchasePurpose            | PurchasePurpose            | Enum       | -                                                 |
| MaterialPurchaseSchedule           | PurchaseSchedule           | Entity     | material\_purchase\_schedule → purchase\_schedule |
| MaterialPurchaseScheduleRepository | PurchaseScheduleRepository | Repository | -                                                 |
| MaterialPurchaseScheduleStatus     | PurchaseScheduleStatus     | Enum       | -                                                 |

### 2.2 应用层

| 原名称                                | 新名称                        | 类型         |
| ---------------------------------- | -------------------------- | ---------- |
| MaterialPurchaseFeeDto             | PurchaseFeeDto             | DTO        |
| MaterialPurchaseFeeConverter       | PurchaseFeeConverter       | Converter  |
| MaterialPurchaseScheduleService    | PurchaseScheduleService    | Service    |
| MaterialPurchaseScheduleController | PurchaseScheduleController | Controller |
| MaterialPurchaseScheduleConverter  | PurchaseScheduleConverter  | Converter  |
| MaterialPurchaseScheduleDto        | PurchaseScheduleDto        | DTO        |
| MaterialPurchaseScheduleVo         | PurchaseScheduleVo         | VO         |
| MaterialPurchaseScheduleQuery      | PurchaseScheduleQuery      | Query      |

### 2.3 字段名映射

| 原字段                        | 新字段                | 出现位置                       |
| -------------------------- | ------------------ | -------------------------- |
| `materialPurchaseFee`      | `purchaseFee`      | DTO/VO                     |
| `materialPurchaseSchedule` | `purchaseSchedule` | DTO/VO                     |
| `purpose`                  | `purpose`          | 保持不变（类型改为 PurchasePurpose） |

### 2.4 API路径映射

| 原API                         | 新API                 |
| ---------------------------- | -------------------- |
| `materialPurchaseFee.*`      | `purchaseFee.*`      |
| `materialPurchaseSchedule.*` | `purchaseSchedule.*` |

***

## 三、文件操作清单

### 3.1 后端领域层

| 操作  | 文件路径                                                                                                   | <br />                        |
| --- | ------------------------------------------------------------------------------------------------------ | :---------------------------- |
| 重命名 | `domain/material/purchase/MaterialPurchaseFee.java` → `PurchaseFee.java`                               | <br />                        |
| 重命名 | `domain/material/purchase/MaterialPurchaseFeeRepository.java` → `PurchaseFeeRepository.java`           | <br />                        |
| 重命名 | `domain/material/purchase/MaterialPurchasePurpose.java` → `PurchasePurpose.java`                       | <br />                        |
| 重命名 | `domain/material/purchase/MaterialPurchaseSchedule.java` → `PurchaseSchedule.java`                     | <br />                        |
| 重命名 | `domain/material/purchase/MaterialPurchaseScheduleRepository.java` → `PurchaseScheduleRepository.java` | <br />                        |
| 重命名 | `domain/material/purchase/MaterialPurchaseScheduleStatus.java` → `PurchaseScheduleStatus.java`         | <br />                        |
| 修改  | `domain/material/purchase/PurchaseOrder.java`                                                          | 更新 MaterialPurchasePurpose 引用 |
| 修改  | `domain/material/purchase/PurchaseOrderEntry.java`                                                     | 更新 MaterialPurchasePurpose 引用 |
| 修改  | `domain/material/request/MaterialRequest.java`                                                         | 更新关联引用                        |
| 修改  | `domain/inventory/stock/Stock.java`                                                                    | 更新关联引用                        |
| 修改  | `domain/inventory/transaction/StockTransaction.java`                                                   | 更新关联引用                        |
| 修改  | `domain/material/receive/MaterialReceipt.java`                                                         | 更新 MaterialPurchasePurpose 引用 |
| 修改  | `domain/inventory/transfer/MaterialTransferSchedule.java`                                              | 更新 MaterialPurchasePurpose 引用 |

### 3.2 后端应用层

| 操作  | 文件路径                                                                                                 | <br />                        |
| --- | ---------------------------------------------------------------------------------------------------- | :---------------------------- |
| 重命名 | `application/model/dto/MaterialPurchaseFeeDto.java` → `PurchaseFeeDto.java`                          | <br />                        |
| 重命名 | `application/converter/MaterialPurchaseFeeConverter.java` → `PurchaseFeeConverter.java`              | <br />                        |
| 重命名 | `application/service/MaterialPurchaseScheduleService.java` → `PurchaseScheduleService.java`          | <br />                        |
| 重命名 | `application/controller/MaterialPurchaseScheduleController.java` → `PurchaseScheduleController.java` | <br />                        |
| 重命名 | `application/converter/MaterialPurchaseScheduleConverter.java` → `PurchaseScheduleConverter.java`    | <br />                        |
| 重命名 | `application/model/dto/MaterialPurchaseScheduleDto.java` → `PurchaseScheduleDto.java`                | <br />                        |
| 重命名 | `application/model/vo/MaterialPurchaseScheduleVo.java` → `PurchaseScheduleVo.java`                   | <br />                        |
| 重命名 | `application/model/query/MaterialPurchaseScheduleQuery.java` → `PurchaseScheduleQuery.java`          | <br />                        |
| 修改  | `application/service/PurchaseOrderService.java`                                                      | 更新 MaterialPurchaseFee 引用     |
| 修改  | `application/controller/PurchaseOrderController.java`                                                | 更新 MaterialPurchaseFee 引用     |
| 修改  | `application/manager/PurchaseManager.java`                                                           | 更新引用                          |
| 修改  | `application/manager/StockManager.java`                                                              | 更新引用                          |
| 修改  | `application/manager/MaterialCalculator.java`                                                        | 更新引用                          |
| 修改  | `application/service/BulkOrderService.java`                                                          | 更新引用                          |
| 修改  | `application/service/MaterialReceiptService.java`                                                    | 更新引用                          |
| 修改  | `application/model/dto/MaterialReceiptDto.java`                                                      | 更新 MaterialPurchasePurpose 引用 |
| 修改  | `application/model/dto/PurchaseOrderDto.java`                                                        | 更新 MaterialPurchasePurpose 引用 |
| 修改  | `application/model/vo/PurchaseOrderVo.java`                                                          | 更新 MaterialPurchasePurpose 引用 |
| 修改  | `application/model/query/PurchaseOrderQuery.java`                                                    | 更新 MaterialPurchasePurpose 引用 |

### 3.3 前端UI层

| 操作  | 文件路径                                                                          | <br /> |
| --- | ----------------------------------------------------------------------------- | :----- |
| 重命名 | `api/materialPurchaseFeeApi.ts` → `purchaseFeeApi.ts`                         | <br /> |
| 重命名 | `api/materialPurchaseScheduleApi.ts` → `purchaseScheduleApi.ts`               | <br /> |
| 重命名 | `model/dto/MaterialPurchaseFeeDto.ts` → `PurchaseFeeDto.ts`                   | <br /> |
| 重命名 | `model/dto/MaterialPurchaseScheduleDto.ts` → `PurchaseScheduleDto.ts`         | <br /> |
| 重命名 | `model/vo/MaterialPurchaseScheduleVo.ts` → `PurchaseScheduleVo.ts`            | <br /> |
| 重命名 | `model/query/MaterialPurchaseScheduleQuery.ts` → `PurchaseScheduleQuery.ts`   | <br /> |
| 重命名 | `model/enums/MaterialPurchasePurpose.ts` → `PurchasePurpose.ts`               | <br /> |
| 重命名 | `model/enums/MaterialPurchaseScheduleStatus.ts` → `PurchaseScheduleStatus.ts` | <br /> |
| 重命名 | `view/manager/MaterialPurchaseScheduleMgr.vue` → `PurchaseScheduleMgr.vue`    | <br /> |
| 修改  | `view/domain/material/PurchaseOrderSchedules.vue`                             | 更新引用   |
| 修改  | `dictionary/SysDictionary.ts`                                                 | 更新枚举引用 |
| 修改  | `AppDescriptor.ts`                                                            | 更新路由配置 |

***

## 四、数据库变更

| 原表名                          | 新表名                 | SQL                                                                   |
| ---------------------------- | ------------------- | --------------------------------------------------------------------- |
| `material_purchase_fee`      | `purchase_fee`      | `ALTER TABLE material_purchase_fee RENAME TO purchase_fee;`           |
| `material_purchase_schedule` | `purchase_schedule` | `ALTER TABLE material_purchase_schedule RENAME TO purchase_schedule;` |

***

## 五、执行步骤

### 阶段一：后端领域层重构

1. 重命名枚举 `MaterialPurchasePurpose` → `PurchasePurpose`
2. 重命名枚举 `MaterialPurchaseScheduleStatus` → `PurchaseScheduleStatus`
3. 重命名实体 `MaterialPurchaseFee` → `PurchaseFee`，更新表名
4. 重命名实体 `MaterialPurchaseSchedule` → `PurchaseSchedule`，更新表名
5. 重命名 Repository 文件
6. 更新所有引用类的 import
7. **编译验证**

### 阶段二：后端应用层重构

1. 重命名 DTO/VO/Query 文件
2. 重命名 Converter 文件
3. 重命名 Service/Controller 文件
4. 更新所有引用
5. **编译验证 + 测试验证**

### 阶段三：前端重构

1. 重命名 API/DTO/VO/Query/Enum 文件
2. 重命名 Vue 组件文件
3. 更新所有引用
4. **类型检查验证**

### 阶段四：数据库迁移

1. 创建迁移脚本
2. 执行迁移

***

## 六、验证清单

### 后端验证

* [ ] 领域层编译通过

* [ ] 应用层编译通过

* [ ] 单元测试通过

* [ ] API 路径正确

### 前端验证

* [ ] 类型检查通过

* [ ] 页面加载正常

* [ ] 功能正常

***

## 七、注意事项

### 7.1 区分两个 Fee 实体

* **PurchaseFee**：大货订单的采购费用（关联 BulkOrder）

* **PurchaseOrderFee**：采购合同的费用（关联 PurchaseOrder）

这两个是不同的实体，不要混淆！

### 7.2 PurchaseSchedule 的关联

`PurchaseSchedule` 同时关联：

* `MaterialRequest`（大货采购申请）

* `PurchaseOrder`（采购合同）

在重命名时需要确保关联关系正确。

### 7.3 API路径冲突检查

* 原 `materialPurchaseSchedule.*` 改为 `purchaseSchedule.*`

* 原 `materialPurchaseFee.*` 改为 `purchaseFee.*`

* 确保不与现有 API 冲突

***

## 八、工程量统计

| 层级     | 文件重命名  | 文件修改   | 总计     |
| ------ | ------ | ------ | ------ |
| 后端领域层  | 6      | 8      | 14     |
| 后端应用层  | 8      | 12     | 20     |
| 前端UI层  | 10     | 5      | 15     |
| **合计** | **24** | **25** | **49** |

