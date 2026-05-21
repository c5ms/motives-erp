# Tasks

- [x] Task 1: 后端 DTO 和 Converter
  - [x] SubTask 1.1: 创建 TariffRateDto.java（包含所有字段）
  - [x] SubTask 1.2: 创建 TariffRateQuery.java（查询条件：国家、税种、日期范围）
  - [x] SubTask 1.3: 创建 TariffRateConverter.java（实体与 DTO 转换）

- [x] Task 2: 后端 Repository 查询方法
  - [x] SubTask 2.1: 在 TariffRateRepository 新增 query 方法（动态查询）
  - [x] SubTask 2.2: 新增检查时间段重叠的方法

- [x] Task 3: 后端 Service 层
  - [x] SubTask 3.1: 创建 TariffRateService.java
  - [x] SubTask 3.2: 实现 query 方法（列表查询）
  - [x] SubTask 3.3: 实现 getById 方法（获取详情）
  - [x] SubTask 3.4: 实现 save 方法（创建/更新，包含唯一性校验）
  - [x] SubTask 3.5: 实现 delete 方法（删除）
  - [x] SubTask 3.6: 实现唯一性校验逻辑（时间段重叠检查）

- [x] Task 4: 后端 Controller 层
  - [x] SubTask 4.1: 创建 TariffRateController.java
  - [x] SubTask 4.2: 实现 query 接口（GET /api/tariff-rates）
  - [x] SubTask 4.3: 实现 getById 接口（GET /api/tariff-rates/{id}）
  - [x] SubTask 4.4: 实现 save 接口（POST /api/tariff-rates）
  - [x] SubTask 4.5: 实现 delete 接口（DELETE /api/tariff-rates/{id}）

- [x] Task 5: 前端 DTO 和 API
  - [x] SubTask 5.1: 创建 TariffRateDto.ts
  - [x] SubTask 5.2: 创建 TariffRateQuery.ts
  - [x] SubTask 5.3: 创建 tariffRateApi.ts（标准 CRUD API）

- [x] Task 6: 前端页面
  - [x] SubTask 6.1: 创建 TariffRateMgr.vue（简单模式）
  - [x] SubTask 6.2: 实现列表查询（国家、税种、日期范围查询）
  - [x] SubTask 6.3: 实现新建功能（弹窗编辑）
  - [x] SubTask 6.4: 实现编辑功能（弹窗编辑）
  - [x] SubTask 6.5: 实现删除功能

- [x] Task 7: 路由配置
  - [x] SubTask 7.1: 在路由配置中添加关税税率管理页面

- [x] Task 8: 验证
  - [x] SubTask 8.1: 后端编译验证（./mvnw test）
  - [x] SubTask 8.2: 前端类型检查验证（npm run typecheck）
  - [x] SubTask 8.3: 功能测试验证

# Task Dependencies

- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1, Task 2]
- [Task 4] depends on [Task 3]
- [Task 5] depends on [Task 1]
- [Task 6] depends on [Task 5]
- [Task 7] depends on [Task 6]
- [Task 8] depends on [Task 4, Task 6]