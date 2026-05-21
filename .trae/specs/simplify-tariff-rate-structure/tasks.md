# Tasks

* [ ] Task 1: 后端实体重构

  * [ ] SubTask 1.1: 修改 TariffRate.java，删除 rates 字段，新增 taxType 和 rate 字段

  * [ ] SubTask 1.2: 更新唯一约束为 (country, effective\_date, expiry\_date, tax\_type)

  * [ ] SubTask 1.3: 删除 TaxRateItem.java 文件

  * [ ] SubTask 1.4: 更新 validate() 方法，移除 rates 相关校验

  * [ ] SubTask 1.5: 删除 getTotalRate() 方法（移至 Service 层）

* [ ] Task 2: 后端 Repository 重构

  * [ ] SubTask 2.1: 修改 TariffRateRepository.java，更新查询方法

  * [ ] SubTask 2.2: 新增 findByCountryAndEffectiveDateAndTaxType 方法

  * [ ] SubTask 2.3: 更新 JPQL 查询语句

* [ ] Task 3: 后端 DTO 重构

  * [ ] SubTask 3.1: 修改 TariffRateCountryDto.java，删除 rates 字段，新增 taxType 和 rate

  * [ ] SubTask 3.2: 修改 TariffRateSummaryDto.java，删除 rateCount 和 totalRate，新增 taxType 和 rate

  * [ ] SubTask 3.3: 删除 TaxRateDto.java（如不再需要）

  * [ ] SubTask 3.4: 修改 TaxRateMaintainResult.java，简化返回结构

* [ ] Task 4: 后端 Service 重构

  * [ ] SubTask 4.1: 修改 TariffRateService.java，改为标准 CRUD 方法

  * [ ] SubTask 4.2: 新增 create, update, delete, getById, list 方法

  * [ ] SubTask 4.3: 删除 maintain, getByCountryAndDateRange 方法

  * [ ] SubTask 4.4: 新增 calculateTotalRate 方法（替代实体的 getTotalRate）

  * [ ] SubTask 4.5: 更新 recalculateAffectedShipmentOrders 方法

* [ ] Task 5: 后端 Controller 重构

  * [ ] SubTask 5.1: 修改 TariffRateController.java，改为标准 REST API

  * [ ] SubTask 5.2: 新增 create, update, delete, get, list 接口

  * [ ] SubTask 5.3: 删除 maintain, getByCountryAndDateRange, findByCountryAndDate 接口

* [ ] Task 6: 后端 Infra 层更新

  * [ ] SubTask 6.1: 修改 DefaultTaxRateProvider.java，更新查询逻辑

  * [ ] SubTask 6.2: 更新 findAll 和 findTotalRate 方法

* [ ] Task 7: 前端 DTO 重构

  * [ ] SubTask 7.1: 修改 TariffRateSummaryDto.ts，删除 rateCount 和 totalRate，新增 taxType 和 rate

  * [ ] SubTask 7.2: 修改 TariffRateCountryDto.ts，删除 rates 字段，新增 taxType 和 rate

  * [ ] SubTask 7.3: 删除 TaxRateDto.ts（如不再需要）

  * [ ] SubTask 7.4: 修改 TaxRateMaintainResult.ts，简化结构

* [ ] Task 8: 前端 API 重构

  * [ ] SubTask 8.1: 修改 tariffRateApi.ts，改为标准 CRUD API

  * [ ] SubTask 8.2: 新增 create, update, delete, get, list 方法

  * [ ] SubTask 8.3: 删除 maintain, getByCountryAndDateRange 方法

* [ ] Task 9: 前端页面重构

  * [ ] SubTask 9.1: 修改 TariffRateMgr.vue，改为标准 CRUD 页面

  * [ ] SubTask 9.2: 删除嵌套表格编辑，改为简单表单

  * [ ] SubTask 9.3: 新增税种名称字段

  * [ ] SubTask 9.4: 更新列表显示列

* [ ] Task 10: 前端弹窗更新

  * [ ] SubTask 10.1: 修改 TaxRateDetailDialog.vue，更新查询逻辑

* [ ] Task 11: 数据库迁移

  * [ ] SubTask 11.1: 编写数据迁移脚本，将现有数据拆分

  * [ ] SubTask 11.2: 更新表结构，新增 tax\_type 和 rate 列

  * [ ] SubTask 11.3: 删除 rates JSON 列

  * [ ] SubTask 11.4: 更新唯一约束

* [ ] Task 12: 验证

  * [ ] SubTask 12.1: 后端编译验证

  * [ ] SubTask 12.2: 前端类型检查验证

  * [ ] SubTask 12.3: 功能测试验证

# Task Dependencies

* \[Task 2] depends on \[Task 1]

* \[Task 3] depends on \[Task 1]

* \[Task 4] depends on \[Task 1, Task 2, Task 3]

* \[Task 5] depends on \[Task 4]

* \[Task 6] depends on \[Task 1, Task 2]

* \[Task 7] depends on \[Task 3]

* \[Task 8] depends on \[Task 7]

* \[Task 9] depends on \[Task 8]

* \[Task 10] depends on \[Task 8]

* \[Task 11] depends on \[Task 1]

* \[Task 12] depends on \[Task 5, Task 9]

