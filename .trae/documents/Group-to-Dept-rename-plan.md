# Group → Dept 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| Group | Dept | 领域实体 | 核心实体（用户组→部门） |
| GroupRepository | DeptRepository | Repository | 数据访问层 |
| GroupType | DeptType | 枚举 | 组类型→部门类型 |
| GroupService | DeptService | Service | 业务用例 |
| GroupController | DeptController | Controller | REST API |
| GroupConverter | DeptConverter | Converter | 数据转换 |
| GroupDto | DeptDto | DTO | 数据传输对象 |
| GroupVo | DeptVo | VO | 视图对象 |
| GroupInfoVo | DeptInfoVo | VO | 部门信息VO |
| GroupQuery | DeptQuery | Query | 查询对象 |
| GroupUserDto | DeptUserDto | DTO | 组用户DTO |
| UserGroup | UserDept | 关联实体 | 用户-部门关联 |
| UserGroupRepository | UserDeptRepository | Repository | 用户-部门关联Repository |
| groupApi | deptApi | API | 前端API |
| GroupMgr | DeptMgr | Vue组件 | 页面组件 |
| GroupService.ts | DeptService.ts | Service | 前端Service |

## 二、文件操作清单

### 后端文件 - 需要重命名

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/sys/user/Group.java → Dept.java | 领域实体 |
| 重命名 | domain/sys/user/GroupRepository.java → DeptRepository.java | Repository |
| 重命名 | domain/sys/user/GroupType.java → DeptType.java | 枚举 |
| 重命名 | domain/sys/user/UserGroup.java → UserDept.java | 关联实体 |
| 重命名 | domain/sys/user/UserGroupRepository.java → UserDeptRepository.java | Repository |
| 重命名 | application/service/GroupService.java → DeptService.java | Service |
| 重命名 | application/controller/GroupController.java → DeptController.java | Controller |
| 重命名 | application/converter/GroupConverter.java → DeptConverter.java | Converter |
| 重命名 | application/model/dto/GroupDto.java → DeptDto.java | DTO |
| 重命名 | application/model/vo/GroupVo.java → DeptVo.java | VO |
| 重命名 | application/model/vo/GroupInfoVo.java → DeptInfoVo.java | Info VO |
| 重命名 | application/model/query/GroupQuery.java → DeptQuery.java | Query |
| 重命名 | application/model/dto/GroupUserDto.java → DeptUserDto.java | 用户DTO |

### 后端文件 - 需要修改引用

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | application/service/AuthService.java | Group → Dept引用、groupId → deptId |
| 修改 | application/controller/AuthController.java | GroupDto → DeptDto引用 |
| 修改 | application/converter/UserConvertor.java | Group → Dept引用、groupIds → deptIds |
| 修改 | application/model/dto/UserDto.java | groupIds → deptIds、groups → depts |
| 修改 | application/model/query/AvailableUserQuery.java | groupId → deptId |
| 修改 | application/manager/review/BulkQuotationReviewHandler.java | Group引用更新 |
| 修改 | application/converter/BulkQuotationConverter.java | Group引用更新 |
| 修改 | application/common/Permissions.java | 添加 GROUP 权限（已有） |

### 前端文件 - 需要重命名

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | model/dto/GroupDto.ts → DeptDto.ts | DTO接口 |
| 重命名 | model/vo/GroupVo.ts → DeptVo.ts | VO接口 |
| 重命名 | model/vo/GroupInfoVo.ts → DeptInfoVo.ts | Info VO接口 |
| 重命名 | model/query/GroupQuery.ts → DeptQuery.ts | Query接口 |
| 重命名 | model/enums/GroupType.ts → DeptType.ts | 枚举 |
| 重命名 | model/dto/GroupUserDto.ts → DeptUserDto.ts | 用户DTO |
| 重命名 | service/GroupService.ts → DeptService.ts | Service |
| 重命名 | api/groupApi.ts → deptApi.ts | API封装 |
| 重命名 | view/manager/GroupMgr.vue → DeptMgr.vue | 页面组件 |

### 前端文件 - 需要修改引用

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | model/dto/UserDto.ts | groupIds → deptIds、groups → depts |
| 修改 | model/dto/UserDeptDto.ts | GroupVo → DeptVo引用 |
| 修改 | store/AuthStore.ts | GroupDto → DeptDto、groupList → deptList |
| 修改 | api/authApi.ts | GroupDto → DeptDto引用 |
| 修改 | AppDescriptor.ts | GroupMgr → DeptMgr引用、菜单标签"用户组"→"部门" |
| 修改 | common/SystemPages.ts | GroupMgr → DeptMgr |
| 修改 | common/permissions.ts | Group → Dept 权限名称 |
| 修改 | dictionary/SysDictionary.ts | GroupType → DeptType |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| groupId (UserGroup) | deptId | 外键 | 用户-部门关联实体 |
| groupId (AvailableUserQuery) | deptId | 参数 | 查询参数 |
| groupIds (UserDto) | deptIds | 列表 | 用户DTO |
| groups (UserDto) | depts | 列表 | 部门信息列表 |
| groupIds (UserDeptDto) | deptIds | 列表 | 用户部门DTO |
| groups (UserDeptDto) | depts | 列表 | 部门信息列表 |
| groupList (AuthStore) | deptList | 列表 | 认证状态 |

### 注意：不需要修改的字段

以下字段是钉钉部门相关，**不需要修改**：
- Group.deptCode - 部门编号（保留）
- Group.dingDeptId - 钉钉部门ID（保留）
- DingDept.deptId - 钉钉部门ID（保留）
- DingUser.deptId - 钉钉用户主部门ID（保留）

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| group.save | dept.save | 保存部门 |
| group.getById | dept.getById | 根据ID获取 |
| group.delete | dept.delete | 删除部门 |
| group.query | dept.query | 分页查询 |
| group.listAllActive | dept.listAllActive | 获取所有活跃部门 |
| group.listUsers | dept.listUsers | 查询部门下用户 |
| group.listAvailableUsers | dept.listAvailableUsers | 查询可添加用户 |
| group.addUser | dept.addUser | 添加用户到部门 |
| group.removeUser | dept.removeUser | 从部门移除用户 |
| auth.listGroups | auth.listDepts | 列出用户可选部门 |
| auth.switchGroup | auth.switchDept | 切换部门 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| sys_group | sys_dept | ALTER TABLE sys_group RENAME TO sys_dept; |
| sys_user_group | sys_user_dept | ALTER TABLE sys_user_group RENAME TO sys_user_dept; |
| sys_user_group.group_id | sys_user_dept.dept_id | ALTER TABLE sys_user_dept CHANGE group_id dept_id BIGINT NOT NULL; |

### 注意：不需要修改的表/列

以下表/列是钉钉部门相关，**不需要修改**：
- sys_ding_dept 表（钉钉部门）
- sys_ding_user.dept_id 列（钉钉用户主部门）

## 六、执行步骤

### 阶段三：后端重构执行

1. **领域层重构**
   - 重命名 Group.java → Dept.java，更新类名、注释"用户组"→"部门"
   - 重命名 GroupRepository.java → DeptRepository.java
   - 重命名 GroupType.java → DeptType.java，更新枚举值标签
   - 重命名 UserGroup.java → UserDept.java，字段 groupId → deptId
   - 重命名 UserGroupRepository.java → UserDeptRepository.java，更新 JPQL 和方法名

2. **应用层 Model 重构**
   - 重命名 GroupDto.java → DeptDto.java
   - 重命名 GroupVo.java → DeptVo.java
   - 重命名 GroupInfoVo.java → DeptInfoVo.java
   - 重命名 GroupQuery.java → DeptQuery.java
   - 重命名 GroupUserDto.java → DeptUserDto.java
   - 修改 UserDto.java：groupIds → deptIds、groups → depts
   - 修改 AvailableUserQuery.java：groupId → deptId

3. **应用层 Converter 重构**
   - 重命名 GroupConverter.java → DeptConverter.java
   - 修改 UserConvertor.java：Group → Dept引用

4. **应用层 Service 重构**
   - 重命名 GroupService.java → DeptService.java
   - 修改 AuthService.java：Group → Dept引用、groupId → deptId

5. **应用层 Controller 重构**
   - 重命名 GroupController.java → DeptController.java，更新 API 路径
   - 修改 AuthController.java：GroupDto → DeptDto

### 阶段四：前端重构执行

1. **Model 层重构**
   - 重命名 GroupDto.ts → DeptDto.ts
   - 重命名 GroupVo.ts → DeptVo.ts
   - 重命名 GroupInfoVo.ts → DeptInfoVo.ts
   - 重命名 GroupQuery.ts → DeptQuery.ts
   - 重命名 GroupType.ts → DeptType.ts
   - 重命名 GroupUserDto.ts → DeptUserDto.ts
   - 修改 UserDto.ts：groupIds → deptIds、groups → depts
   - 修改 UserDeptDto.ts：GroupVo → DeptVo引用

2. **API 层重构**
   - 重命名 groupApi.ts → deptApi.ts，更新 API 路径和方法名
   - 修改 authApi.ts：GroupDto → DeptDto引用

3. **Service 层重构**
   - 重命名 GroupService.ts → DeptService.ts

4. **Store 层重构**
   - 修改 AuthStore.ts：GroupDto → DeptDto、groupList → deptList

5. **View 层重构**
   - 重命名 GroupMgr.vue → DeptMgr.vue，更新所有引用和字段绑定
   - 修改 AppDescriptor.ts：GroupMgr → DeptMgr、菜单标签
   - 修改 SystemPages.ts：GroupMgr → DeptMgr
   - 修改 permissions.ts：Group 权限名称
   - 修改 SysDictionary.ts：GroupType → DeptType

### 阶段五：验证与修复

1. 后端编译：`./mvnw compile`
2. 后端测试：`./mvnw test`
3. 前端类型检查：`npm run typecheck`
4. 启动服务验证功能

### 阶段六：数据库迁移

执行迁移脚本（生产环境需 DBA 审核）

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常：部门管理、用户-部门授权
- [ ] API 调用正常
- [ ] 数据库迁移完成

## 八、风险提示

### 高风险点

1. **API 路径变更**：所有 `group.*` API 需同步更新为 `dept.*`
2. **字段名变更**：`groupId` → `deptId` 在多处使用，需全局替换
3. **AuthStore 状态**：`groupList` → `deptList` 影响登录和部门切换功能
4. **数据库迁移**：表重命名需考虑锁表时间

### 不需要重命名的文件

以下文件是其他业务概念，**不需要重命名**：
- BulkBomGroup.java / BulkBomGroupDto.java - 大货BOM分组
- SettlementReceiptGroupDto.java - 结算按收料单分组
- PaymentRequestContractAdvanceGroupDto.java - 付款申请按合同分组

## 九、统计

| 类别 | 数量 |
|------|------|
| 后端文件重命名 | 13 |
| 后端文件修改 | 8 |
| 前端文件重命名 | 10 |
| 前端文件修改 | 8 |
| API 路径变更 | 11 |
| 数据库表变更 | 2 |
| 数据库列变更 | 1 |