# Tasks

## 后端删除任务

- [x] Task 1: 删除调厂实体和枚举
  - [x] 删除 `domain/production/transfer/ProductionTransfer.java`
  - [x] 删除 `domain/production/transfer/ProductionTransferRepository.java`
  - [x] 删除 `domain/production/transfer/ProductionTransferMode.java`
  - [x] 删除 `domain/production/transfer/ProductionTransferStatus.java`

- [x] Task 2: 删除调厂应用层代码
  - [x] 删除 `application/service/ProductionTransferService.java`
  - [x] 删除 `application/controller/ProductionTransferController.java`
  - [x] 删除 `application/converter/ProductionTransferConverter.java`
  - [x] 删除 `application/model/dto/ProductionTransferDto.java`
  - [x] 删除 `application/model/query/ProductionTransferQuery.java`

- [x] Task 3: 修改排产状态枚举
  - [x] 从 `ProductionScheduleStatus.java` 中删除 `TRANSFERRED` 枚举值
  - [x] 删除注释中调厂相关描述

- [x] Task 4: 修改排产实体
  - [x] 删除 `ProductionSchedule.java` 中调厂相关注释

- [x] Task 5: 修改 ProductionManager
  - [x] 删除 `transferSchedule` 方法
  - [x] 删除 `revokeScheduleTransfer` 方法
  - [x] 删除 `syncOrderScheduleProgress` 方法中对 `TRANSFERRED` 状态的过滤

- [x] Task 6: 修改排产权限检查器
  - [x] 修改 `ProductionScheduleActionChecker.java` 中拆分提示文案

## 前端删除任务

- [x] Task 7: 删除调厂页面和组件
  - [x] 删除 `application/view/manager/ProductionTransferMgr.vue`
  - [x] 删除 `application/view/domain/production/ProductionTransferEdit.vue`

- [x] Task 8: 删除调厂 API 和服务
  - [x] 删除 `application/api/productionTransferApi.ts`
  - [x] 删除 `application/service/ProductionTransferService.ts`

- [x] Task 9: 删除调厂数据模型
  - [x] 删除 `application/model/dto/ProductionTransferDto.ts`
  - [x] 删除 `application/model/query/ProductionTransferQuery.ts`
  - [x] 删除 `application/model/enums/ProductionTransferMode.ts`
  - [x] 删除 `application/model/enums/ProductionTransferStatus.ts`

- [x] Task 10: 修改前端配置文件
  - [x] 从 `AppDescriptor.ts` 中删除调厂路由配置
  - [x] 从 `SysDictionary.ts` 中删除调厂字典配置

- [x] Task 11: 修改排产相关文件
  - [x] 从 `ProductionScheduleStatus.ts` 中删除 `TRANSFERRED` 枚举值
  - [x] 修改 `ProductionScheduler.vue` 中提示文案

## 数据库任务

- [x] Task 12: 创建数据库迁移脚本
  - [x] 创建删除 `production_transfer` 表的 SQL 脚本

## 验证任务

- [x] Task 13: 运行后端测试
  - [x] 执行 `./mvnw test` 确保测试通过

- [x] Task 14: 运行前端类型检查
  - [x] 执行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 3 ~ Task 6 可并行执行
- Task 7 ~ Task 11 可并行执行
- Task 13 依赖 Task 1 ~ Task 6
- Task 14 依赖 Task 7 ~ Task 11
