# Tasks

## 后端开发任务

- [ ] Task 1: 创建 CollaboratorAccount 实体和相关枚举
  - [ ] SubTask 1.1: 创建 AccountStatus 枚举（domain/sys/collaborator/AccountStatus.java）
  - [ ] SubTask 1.2: 创建 PartnerType 枚举（domain/sys/collaborator/PartnerType.java）
  - [ ] SubTask 1.3: 创建 CollaboratorAccount 实体（domain/sys/collaborator/CollaboratorAccount.java）
  - [ ] SubTask 1.4: 创建 CollaboratorAccountRepository（domain/sys/collaborator/CollaboratorAccountRepository.java）

- [ ] Task 2: 创建 Model 层对象
  - [ ] SubTask 2.1: 创建 CreateCollaboratorAccountCommand（application/model/command/CreateCollaboratorAccountCommand.java）
  - [ ] SubTask 2.2: 创建 CollaboratorAccountDto（application/model/dto/CollaboratorAccountDto.java）

- [ ] Task 3: 创建密码加密支持类
  - [ ] SubTask 3.1: 创建 PasswordEncryptor（application/service/support/PasswordEncryptor.java）

- [ ] Task 4: 创建 Converter
  - [ ] SubTask 4.1: 创建 CollaboratorAccountConverter（application/converter/CollaboratorAccountConverter.java）

- [ ] Task 5: 创建 Service 层
  - [ ] SubTask 5.1: 创建 CollaboratorAccountService（application/service/CollaboratorAccountService.java）

- [ ] Task 6: 创建 Controller 层
  - [ ] SubTask 6.1: 创建 CollaboratorAccountController（application/controller/CollaboratorAccountController.java）

- [ ] Task 7: 运行后端测试验证
  - [ ] SubTask 7.1: 执行 `./mvnw test` 确保测试通过

## 前端开发任务

- [ ] Task 8: 创建前端 Model 和 API
  - [ ] SubTask 8.1: 创建 PartnerType 枚举（application/model/enums/PartnerType.ts）
  - [ ] SubTask 8.2: 创建 AccountStatus 枚举（application/model/enums/AccountStatus.ts）
  - [ ] SubTask 8.3: 创建 CollaboratorAccountDto（application/model/dto/CollaboratorAccountDto.ts）
  - [ ] SubTask 8.4: 创建 CreateCollaboratorAccountCommand（application/model/command/CreateCollaboratorAccountCommand.ts）
  - [ ] SubTask 8.5: 创建 collaboratorAccountApi.ts（application/api/collaboratorAccountApi.ts）

- [ ] Task 9: 创建开通账号弹窗组件
  - [ ] SubTask 9.1: 创建 CollaboratorAccountCreateDialog.vue（application/view/domain/factory/CollaboratorAccountCreateDialog.vue）

- [ ] Task 10: 修改工厂管理页面
  - [ ] SubTask 10.1: 在 FactoryMgr.vue 新增协同账号列
  - [ ] SubTask 10.2: 在 FactoryMgr.vue 新增开通账号按钮和弹窗集成
  - [ ] SubTask 10.3: 在 FactoryMgr.vue 新增禁用/启用账号按钮

- [ ] Task 11: 运行前端类型检查验证
  - [ ] SubTask 11.1: 执行 `npm run typecheck` 确保类型正确

# Task Dependencies

- Task 2 依赖 Task 1（Model 层需要枚举类型）
- Task 4 依赖 Task 1 和 Task 2（Converter 需要实体和 DTO）
- Task 5 依赖 Task 1、Task 2、Task 3、Task 4（Service 需要所有支持类）
- Task 6 依赖 Task 5（Controller 需要 Service）
- Task 7 依赖 Task 1-6（测试需要所有后端代码）
- Task 8 可与 Task 1-6 并行执行
- Task 9 依赖 Task 8（弹窗需要 API 和 Model）
- Task 10 依赖 Task 8 和 Task 9（页面修改需要 API 和弹窗）
- Task 11 依赖 Task 8-10（类型检查需要所有前端代码）