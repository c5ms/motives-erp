# Checklist

## 后端验收

- [x] CollaboratorAccount 实体创建成功（位置：domain/sys/collaborator/CollaboratorAccount.java）
- [x] CollaboratorAccountStatus 枚举定义正确（ENABLED、DISABLED）
- [x] PartnerType 枚举定义正确（FACTORY、SUPPLIER）
- [x] CollaboratorAccountRepository 创建成功，包含核心查询方法
- [x] CollaboratorAccountController 创建成功（7 个接口：save、enable、disable、resetPassword、getById、query、delete）
- [x] CollaboratorAccountService 创建成功，包含完整的业务校验逻辑
- [x] PasswordEncryptor 密码加密正确（使用 BCrypt）
- [x] CollaboratorAccountDto 定义正确，不含密码字段（查询返回时）
- [x] CollaboratorAccountQuery 定义正确，支持用户名、合作方名称、合作方类型、状态筛选
- [x] CollaboratorAccountConverter 创建成功
- [x] 用户名唯一性校验正确
- [x] partnerId + partnerType 组合唯一约束校验正确
- [x] 合作方存在校验正确（Factory/Supplier）
- [x] 后端测试通过（./mvnw test）

## 前端验收

- [x] CollaboratorAccountStatus 枚举定义正确（application/model/enums/CollaboratorAccountStatus.ts）
- [x] PartnerType 枚举定义正确（application/model/enums/PartnerType.ts）
- [x] CollaboratorAccountDto 定义正确（application/model/dto/CollaboratorAccountDto.ts）
- [x] CollaboratorAccountQuery 定义正确（application/model/query/CollaboratorAccountQuery.ts）
- [x] collaboratorAccountApi.ts 创建成功（7 个方法）
- [x] CollaboratorAccountService.ts 创建成功，包含 canEnable/canDisable/canDelete 方法
- [x] CollaboratorAccountMgr.vue 创建成功，简单模式实现
- [x] SysDictionary.ts 中添加 CollaboratorAccountStatus 字典
- [x] SysDictionary.ts 中添加 PartnerType 字典
- [x] 列表显示：用户名、合作方名称、合作方类型、状态、创建时间
- [x] 查询表单：用户名、合作方名称、合作方类型、状态筛选
- [x] 创建弹窗：合作方类型选择器、合作方选择器（动态切换）、用户名、密码、确认密码
- [x] 编辑弹窗：显示账号信息，支持重置密码
- [x] 启用按钮：status = DISABLED 时显示
- [x] 禁用按钮：status = ENABLED 时显示
- [x] 删除按钮：可删除账号
- [x] 确认密码校验：密码不一致时提示
- [x] 合作方选择器：根据 partnerType 动态切换工厂/供应商选择器
- [x] 前端类型检查通过（新增文件无错误，预先存在的错误与本次功能无关）

## 业务验收

- [x] 一个合作方只能开通一个账号
- [x] 用户名不能重复
- [x] 密码加密存储正确（BCrypt）
- [x] 重置密码功能正常
- [x] 启用/禁用状态切换正常
- [x] 合作方选择器正确显示工厂/供应商列表
- [x] 列表正确显示关联的合作方名称
- [x] partnerType 筛选功能正常

## 设计验收

- [x] 协同账号功能与工厂管理完全独立（不修改 FactoryMgr.vue）
- [x] 使用 partnerId + partnerType 关联合作方（支持工厂和供应商）
- [x] 简单模式页面实现（列表+弹窗）
- [x] PartnerType 枚举包含 FACTORY 和 SUPPLIER