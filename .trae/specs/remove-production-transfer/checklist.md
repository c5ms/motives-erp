# Checklist

## 后端删除验证

- [x] `ProductionTransfer.java` 实体文件已删除
- [x] `ProductionTransferRepository.java` 已删除
- [x] `ProductionTransferMode.java` 枚举文件已删除
- [x] `ProductionTransferStatus.java` 枚举文件已删除
- [x] `ProductionTransferService.java` 已删除
- [x] `ProductionTransferController.java` 已删除
- [x] `ProductionTransferConverter.java` 已删除
- [x] `ProductionTransferDto.java` 已删除
- [x] `ProductionTransferQuery.java` 已删除

## 后端修改验证

- [x] `ProductionScheduleStatus.java` 中 `TRANSFERRED` 枚举值已删除
- [x] `ProductionSchedule.java` 中调厂相关注释已删除
- [x] `ProductionManager.java` 中 `transferSchedule` 方法已删除
- [x] `ProductionManager.java` 中 `revokeScheduleTransfer` 方法已删除
- [x] `ProductionManager.java` 中 `TRANSFERRED` 状态过滤已删除
- [x] `ProductionScheduleActionChecker.java` 中拆分提示文案已修改

## 前端删除验证

- [x] `ProductionTransferMgr.vue` 页面已删除
- [x] `ProductionTransferEdit.vue` 页面已删除
- [x] `productionTransferApi.ts` API 文件已删除
- [x] `ProductionTransferService.ts` 服务文件已删除
- [x] `ProductionTransferDto.ts` DTO 文件已删除
- [x] `ProductionTransferQuery.ts` Query 文件已删除
- [x] `ProductionTransferMode.ts` 枚举文件已删除
- [x] `ProductionTransferStatus.ts` 枚举文件已删除

## 前端修改验证

- [x] `AppDescriptor.ts` 中调厂路由配置已删除
- [x] `SysDictionary.ts` 中调厂字典配置已删除
- [x] `ProductionScheduleStatus.ts` 中 `TRANSFERRED` 枚举值已删除
- [x] `ProductionScheduler.vue` 中提示文案已修改

## 数据库验证

- [x] 删除 `production_transfer` 表的 SQL 脚本已创建

## 测试验证

- [x] 后端测试 `./mvnw test` 通过
- [x] 前端类型检查 `npm run typecheck` 通过（调厂相关代码已删除，其他已存在错误与本次修改无关）
