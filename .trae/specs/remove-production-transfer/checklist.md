# Checklist

## 后端删除验证

- [ ] `ProductionTransfer.java` 实体文件已删除
- [ ] `ProductionTransferRepository.java` 已删除
- [ ] `ProductionTransferMode.java` 枚举文件已删除
- [ ] `ProductionTransferStatus.java` 枚举文件已删除
- [ ] `ProductionTransferService.java` 已删除
- [ ] `ProductionTransferController.java` 已删除
- [ ] `ProductionTransferConverter.java` 已删除
- [ ] `ProductionTransferDto.java` 已删除
- [ ] `ProductionTransferQuery.java` 已删除

## 后端修改验证

- [ ] `ProductionScheduleStatus.java` 中 `TRANSFERRED` 枚举值已删除
- [ ] `ProductionSchedule.java` 中调厂相关注释已删除
- [ ] `ProductionManager.java` 中 `transferSchedule` 方法已删除
- [ ] `ProductionManager.java` 中 `revokeScheduleTransfer` 方法已删除
- [ ] `ProductionManager.java` 中 `TRANSFERRED` 状态过滤已删除
- [ ] `ProductionScheduleActionChecker.java` 中拆分提示文案已修改

## 前端删除验证

- [ ] `ProductionTransferMgr.vue` 页面已删除
- [ ] `ProductionTransferEdit.vue` 页面已删除
- [ ] `productionTransferApi.ts` API 文件已删除
- [ ] `ProductionTransferService.ts` 服务文件已删除
- [ ] `ProductionTransferDto.ts` DTO 文件已删除
- [ ] `ProductionTransferQuery.ts` Query 文件已删除
- [ ] `ProductionTransferMode.ts` 枚举文件已删除
- [ ] `ProductionTransferStatus.ts` 枚举文件已删除

## 前端修改验证

- [ ] `AppDescriptor.ts` 中调厂路由配置已删除
- [ ] `SysDictionary.ts` 中调厂字典配置已删除
- [ ] `ProductionScheduleStatus.ts` 中 `TRANSFERRED` 枚举值已删除
- [ ] `ProductionScheduler.vue` 中提示文案已修改

## 数据库验证

- [ ] 删除 `production_transfer` 表的 SQL 脚本已创建

## 测试验证

- [ ] 后端测试 `./mvnw test` 通过
- [ ] 前端类型检查 `npm run typecheck` 通过
