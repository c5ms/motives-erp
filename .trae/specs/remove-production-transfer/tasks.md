# Tasks

## 后端删除任务

- [ ] Task 1: 删除调厂实体和枚举
  - [ ] 删除 `domain/production/transfer/ProductionTransfer.java`
  - [ ] 删除 `domain/production/transfer/ProductionTransferRepository.java`
  - [ ] 删除 `domain/production/transfer/ProductionTransferMode.java`
  - [ ] 删除 `domain/production/transfer/ProductionTransferStatus.java`

- [ ] Task 2: 删除调厂应用层代码
  - [ ] 删除 `application/service/ProductionTransferService.java`
  - [ ] 删除 `application/controller/ProductionTransferController.java`
  - [ ] 删除 `application/converter/ProductionTransferConverter.java`
  - [ ] 删除 `application/model/dto/ProductionTransferDto.java`
  - [ ] 删除 `application/model/query/ProductionTransferQuery.java`

- [ ] Task 3: 修改排产状态枚举
  - [ ] 从 `ProductionScheduleStatus.java` 中删除 `TRANSFERRED` 枚举值
  - [ ] 删除注释中调厂相关描述

- [ ] Task 4: 修改排产实体
  - [ ] 删除 `ProductionSchedule.java` 中调厂相关注释

- [ ] Task 5: 修改 ProductionManager
  - [ ] 删除 `transferSchedule` 方法
  - [ ] 删除 `revokeScheduleTransfer` 方法
  - [ ] 删除 `syncOrderScheduleProgress` 方法中对 `TRANSFERRED` 状态的过滤

- [ ] Task 6: 修改排产权限检查器
  - [ ] 修改 `ProductionScheduleActionChecker.java` 中拆分提示文案

## 前端删除任务

- [ ] Task 7: 删除调厂页面和组件
  - [ ] 删除 `application/view/manager/ProductionTransferMgr.vue`
  - [ ] 删除 `application/view/domain/production/ProductionTransferEdit.vue`

- [ ] Task 8: 删除调厂 API 和服务
  - [ ] 删除 `application/api/productionTransferApi.ts`
  - [ ] 删除 `application/service/ProductionTransferService.ts`

- [ ] Task 9: 删除调厂数据模型
  - [ ] 删除 `application/model/dto/ProductionTransferDto.ts`
  - [ ] 删除 `application/model/query/ProductionTransferQuery.ts`
  - [ ] 删除 `application/model/enums/ProductionTransferMode.ts`
  - [ ] 删除 `application/model/enums/ProductionTransferStatus.ts`

- [ ] Task 10: 修改前端配置文件
  - [ ] 从 `AppDescriptor.ts` 中删除调厂路由配置
  - [ ] 从 `SysDictionary.ts` 中删除调厂字典配置

- [ ] Task 11: 修改排产相关文件
  - [ ] 从 `ProductionScheduleStatus.ts` 中删除 `TRANSFERRED` 枚举值
  - [ ] 修改 `ProductionScheduler.vue` 中提示文案

## 数据库任务

- [ ] Task 12: 创建数据库迁移脚本
  - [ ] 创建删除 `production_transfer` 表的 SQL 脚本

## 验证任务

- [ ] Task 13: 运行后端测试
  - [ ] 执行 `./mvnw test` 确保测试通过

- [ ] Task 14: 运行前端类型检查
  - [ ] 执行 `npm run typecheck` 确保类型正确

# Task Dependencies
- Task 3 ~ Task 6 可并行执行
- Task 7 ~ Task 11 可并行执行
- Task 13 依赖 Task 1 ~ Task 6
- Task 14 依赖 Task 7 ~ Task 11
