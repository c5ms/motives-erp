# Checklist

## 后端验收

- [ ] CollaboratorAccount 实体创建成功（位置：domain/sys/collaborator/CollaboratorAccount.java）
- [ ] AccountStatus 枚举定义正确（ENABLED、DISABLED）
- [ ] PartnerType 枚举定义正确（FACTORY、SUPPLIER）
- [ ] CollaboratorAccountRepository 创建成功，包含核心查询方法
- [ ] CollaboratorAccountController 创建成功（4 个接口：create、disable、enable、getByPartner）
- [ ] CollaboratorAccountService 创建成功，包含完整的业务校验逻辑
- [ ] PasswordEncryptor 密码加密正确（使用 BCrypt）
- [ ] CreateCollaboratorAccountCommand 定义正确，包含校验注解
- [ ] CollaboratorAccountDto 定义正确，不含密码字段
- [ ] CollaboratorAccountConverter 创建成功
- [ ] 用户名唯一性校验正确
- [ ] partnerId + partnerType 组合唯一约束校验正确
- [ ] 合作方存在校验正确（Factory/Supplier）
- [ ] 后端测试通过（./mvnw test）

## 前端验收

- [ ] PartnerType 枚举定义正确（application/model/enums/PartnerType.ts）
- [ ] AccountStatus 枚举定义正确（application/model/enums/AccountStatus.ts）
- [ ] CollaboratorAccountDto 定义正确（application/model/dto/CollaboratorAccountDto.ts）
- [ ] CreateCollaboratorAccountCommand 定义正确（application/model/command/CreateCollaboratorAccountCommand.ts）
- [ ] collaboratorAccountApi.ts 创建成功（4 个方法）
- [ ] CollaboratorAccountCreateDialog.vue 创建成功，包含表单校验
- [ ] 工厂列表显示协同账号信息（用户名、状态）
- [ ] 开通账号按钮：未开通时显示
- [ ] 禁用账号按钮：status = ENABLED 时显示
- [ ] 重新开通按钮：status = DISABLED 时显示
- [ ] 确认密码校验：密码不一致时提示
- [ ] 前端类型检查通过（npm run typecheck）

## 业务验收

- [ ] 一个工厂只能开通一个账号
- [ ] 用户名不能重复
- [ ] 密码加密存储正确（BCrypt）
- [ ] partnerType 支持工厂和供应商（预留）