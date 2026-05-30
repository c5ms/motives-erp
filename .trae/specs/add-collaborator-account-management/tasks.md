# Tasks

## 后端开发任务

- [x] Task 1: 创建 CollaboratorAccount 实体和相关枚举
  - [x] SubTask 1.1: 创建 CollaboratorAccountStatus 枚举（domain/sys/collaborator/CollaboratorAccountStatus.java）
  - [x] SubTask 1.2: 创建 PartnerType 枚举（domain/sys/collaborator/PartnerType.java）
  - [x] SubTask 1.3: 创建 CollaboratorAccount 实体（domain/sys/collaborator/CollaboratorAccount.java）
  - [x] SubTask 1.4: 创建 CollaboratorAccountRepository（domain/sys/collaborator/CollaboratorAccountRepository.java）

- [x] Task 2: 创建 Model 层对象
  - [x] SubTask 2.1: 创建 CollaboratorAccountDto（application/model/dto/CollaboratorAccountDto.java）
  - [x] SubTask 2.2: 创建 CollaboratorAccountQuery（application/model/query/CollaboratorAccountQuery.java）

- [x] Task 3: 创建密码加密支持类
  - [x] SubTask 3.1: 创建 PasswordEncryptor（application/service/support/PasswordEncryptor.java）

- [x] Task 4: 创建 Converter
  - [x] SubTask 4.1: 创建 CollaboratorAccountConverter（application/converter/CollaboratorAccountConverter.java）

- [x] Task 5: 创建 Service 层
  - [x] SubTask 5.1: 创建 CollaboratorAccountService（application/service/CollaboratorAccountService.java）

- [x] Task 6: 创建 Controller 层
  - [x] SubTask 6.1: 创建 CollaboratorAccountController（application/controller/CollaboratorAccountController.java）

- [x] Task 7: 运行后端测试验证
  - [x] SubTask 7.1: 执行 `./mvnw test` 确保测试通过

## 前端开发任务

- [x] Task 8: 创建前端 Model 和 API
  - [x] SubTask 8.1: 创建 CollaboratorAccountStatus 枚举（application/model/enums/CollaboratorAccountStatus.ts）
  - [x] SubTask 8.2: PartnerType 枚举已存在于项目中
  - [x] SubTask 8.3: 创建 CollaboratorAccountDto（application/model/dto/CollaboratorAccountDto.ts）
  - [x] SubTask 8.4: 创建 CollaboratorAccountQuery（application/model/query/CollaboratorAccountQuery.ts）
  - [x] SubTask 8.5: 创建 collaboratorAccountApi.ts（application/api/collaboratorAccountApi.ts）

- [x] Task 9: 创建前端 Service
  - [x] SubTask 9.1: 创建 CollaboratorAccountService（application/service/CollaboratorAccountService.ts）

- [x] Task 10: 创建协同账号管理页面
  - [x] SubTask 10.1: 创建 CollaboratorAccountMgr.vue（application/view/manager/CollaboratorAccountMgr.vue）

- [x] Task 11: 添加字典定义
  - [x] SubTask 11.1: 在 SysDictionary.ts 中添加 CollaboratorAccountStatus 字典
  - [x] SubTask 11.2: PartnerType 字典（已存在于项目中）

- [x] Task 12: 运行前端类型检查验证
  - [x] SubTask 12.1: 执行 `npm run typecheck`（新增文件无错误，预先存在的错误与本次功能无关）

# Task Dependencies

- Task 2 依赖 Task 1（Model 层需要枚举类型）
- Task 4 依赖 Task 1 和 Task 2（Converter 需要实体和 DTO）
- Task 5 依赖 Task 1、Task 2、Task 3、Task 4（Service 需要所有支持类）
- Task 6 依赖 Task 5（Controller 需要 Service）
- Task 7 依赖 Task 1-6（测试需要所有后端代码）
- Task 8 可与 Task 1-6 并行执行
- Task 9 依赖 Task 8（Service 需要 API 和 Model）
- Task 10 依赖 Task 8 和 Task 9（页面需要 API 和 Service）
- Task 11 依赖 Task 8（字典需要枚举）
- Task 12 依赖 Task 8-11（类型检查需要所有前端代码）