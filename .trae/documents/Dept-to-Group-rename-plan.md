# Dept → Group 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| Dept | Group | 领域实体 | 核心实体 |
| DeptRepository | GroupRepository | Repository | 数据访问层 |
| DeptType | GroupType | 枚举 | 部门类型 |
| DeptService | GroupService | Service | 业务用例 |
| DeptController | GroupController | Controller | REST API |
| DeptDto | GroupDto | DTO | 数据传输对象 |
| DeptVo | GroupVo | VO | 视图对象 |
| DeptInfoVo | GroupInfoVo | VO | 部门信息VO |
| DeptQuery | GroupQuery | Query | 查询对象 |
| DeptConverter | GroupConverter | Converter | 数据转换 |

## 二、文件操作清单

### 后端文件 - 需要重命名

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/sys/user/Dept.java → Group.java | 领域实体 |
| 重命名 | domain/sys/user/DeptRepository.java → GroupRepository.java | Repository |
| 重命名 | domain/sys/user/DeptType.java → GroupType.java | 枚举 |
| 重命名 | application/service/DeptService.java → GroupService.java | Service |
| 重命名 | application/controller/DeptController.java → GroupController.java | Controller |
| 重命名 | application/model/dto/DeptDto.java → GroupDto.java | DTO |
| 重命名 | application/model/vo/DeptVo.java → GroupVo.java | VO |
| 重命名 | application/model/vo/DeptInfoVo.java → GroupInfoVo.java | Info VO |
| 重命名 | application/model/query/DeptQuery.java → GroupQuery.java | Query |
| 重命名 | application/converter/DeptConverter.java → GroupConverter.java | Converter |

### 后端文件 - 需要修改引用

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | domain/sys/user/UserDept.java | deptId → groupId |
| 修改 | domain/sys/user/UserDeptRepository.java | JPQL查询和方法名 |
| 修改 | application/model/dto/UserDeptDto.java | deptIds/depts → groupIds/groups |
| 修改 | application/service/UserDeptService.java | 引用更新 |
| 修改 | application/converter/UserDeptConverter.java | 引用更新 |
| 修改 | application/service/AuthService.java | Dept → Group引用 |
| 修改 | application/infra/CurrentUser.java | deptCode/deptScope → groupCode/groupScope |
| 修改 | application/controller/AuthController.java | 引用更新 |
| 修改 | application/converter/AuthConverter.java | 引用更新 |

### 前端文件 - 需要重命名

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | model/dto/DeptDto.ts → GroupDto.ts | DTO接口 |
| 重命名 | model/vo/DeptVo.ts → GroupVo.ts | VO接口 |
| 重命名 | model/vo/DeptInfoVo.ts → GroupInfoVo.ts | Info VO接口 |
| 重命名 | model/query/DeptQuery.ts → GroupQuery.ts | Query接口 |
| 重命名 | model/enums/DeptType.ts → GroupType.ts | 枚举 |
| 重命名 | service/DeptService.ts → GroupService.ts | Service |
| 重命名 | api/deptApi.ts → groupApi.ts | API封装 |
| 重命名 | view/support/select/DeptSelect.vue → GroupSelect.vue | 选择器组件 |

### 前端文件 - 需要修改引用

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | model/dto/UserDeptDto.ts | deptIds/depts → groupIds/groups |
| 修改 | model/dto/AuthedUserDto.ts | deptCode/deptScope → groupCode/groupScope |
| 修改 | store/AuthStore.ts | deptCode/deptScope/deptList → groupCode/groupScope/groupList |
| 修改 | api/authApi.ts | listDepts/switchDept → listGroups/switchGroup |
| 修改 | api/userDeptApi.ts | 引用更新 |
| 修改 | view/manager/UserDeptMgr.vue | 组件引用和字段绑定 |
| 修改 | view/manager/BulkQuotationMgr.vue | deptCode/deptName → groupCode/groupName |
| 修改 | model/dto/BulkQuotationDto.ts | deptCode/deptName → groupCode/groupName |
| 修改 | App.vue | deptList/deptCode → groupList/groupCode |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| deptId (UserDept) | groupId | 外键 | 用户部门关联 |
| deptIds (UserDeptDto) | groupIds | 列表 | 用户部门授权 |
| depts (UserDeptDto) | groups | 列表 | 部门信息列表 |
| deptCode (CurrentUser/AuthedUserDto) | groupCode | 编码 | 当前用户部门编码 |
| deptScope (CurrentUser/AuthedUserDto) | groupScope | 范围 | 数据权限范围 |
| deptId (Dept实体) | dingDeptId | 外键 | Dept实体中钉钉部门ID（一对一） |

### 注意：不需要修改的字段

以下字段是钉钉部门相关，**不需要修改**：
- DingUser.deptId - 钉钉用户的主部门ID
- DingDept.deptId - 钉钉部门ID
- ProfitRate.department - 利润率配置中的钉钉部门（DingDept）
- LogisticsBillRequestDept.deptId - 物流账单部门（钉钉部门）
- PaymentRequestLogisticsDept.deptId - 付款请求物流部门（钉钉部门）
- OtherFee.deptId - 其他费用部门（钉钉部门）
- BulkOrder.deptId - 大货订单部门（钉钉部门）
- DingApproval.originatorDeptId - 审批发起人部门（钉钉部门）

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| dept.save | group.save | 保存 |
| dept.getById | group.getById | 根据ID获取 |
| dept.delete | group.delete | 删除 |
| dept.query | group.query | 分页查询 |
| dept.listAllActive | group.listAllActive | 获取所有活跃部门 |
| auth.listDepts | auth.listGroups | 列出用户可选部门 |
| auth.switchDept | auth.switchGroup | 切换部门 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| sys_dept | sys_group | ALTER TABLE sys_dept RENAME TO sys_group; |
| sys_user_dept.dept_id | sys_user_dept.group_id | ALTER TABLE sys_user_dept CHANGE dept_id group_id BIGINT; |

### 注意：不需要修改的表/列

以下表/列是钉钉部门相关，**不需要修改**：
- sys_ding_dept 表
- sys_ding_user.dept_id 列
- profit_rate.department_id 列
- logistics_bill_request_dept 表
- payment_request_logistics_dept 表
- other_fee.dept_id 列
- bulk_order.dept_id 列
- ding_approval.originator_dept_id 列

## 六、执行步骤

### 阶段三：后端重构执行

1. 领域层重构
   - 重命名 Dept.java → Group.java
   - 更新实体类名、表名注解、字段名
   - 重命名 DeptRepository.java → GroupRepository.java
   - 重命名 DeptType.java → GroupType.java

2. 应用层 Model 重构
   - 重命名 DeptDto.java → GroupDto.java
   - 重命名 DeptVo.java → GroupVo.java
   - 重命名 DeptInfoVo.java → GroupInfoVo.java
   - 重命名 DeptQuery.java → GroupQuery.java

3. 应用层 Converter 重构
   - 重命名 DeptConverter.java → GroupConverter.java

4. 应用层 Service 重构
   - 重命名 DeptService.java → GroupService.java
   - 修改 UserDeptService.java 引用
   - 修改 AuthService.java 引用

5. 应用层 Controller 重构
   - 重命名 DeptController.java → GroupController.java
   - 修改 AuthController.java 引用

6. 其他组件更新
   - 修改 UserDept.java 字段名
   - 修改 UserDeptRepository.java JPQL和方法名
   - 修改 UserDeptDto.java 字段名
   - 修改 UserDeptConverter.java 引用
   - 修改 CurrentUser.java 字段名

### 阶段四：前端重构执行

1. Model 层重构
   - 重命名 DeptDto.ts → GroupDto.ts
   - 重命名 DeptVo.ts → GroupVo.ts
   - 重命名 DeptInfoVo.ts → GroupInfoVo.ts
   - 重命名 DeptQuery.ts → GroupQuery.ts
   - 重命名 DeptType.ts → GroupType.ts
   - 修改 UserDeptDto.ts 字段名
   - 修改 AuthedUserDto.ts 字段名
   - 修改 BulkQuotationDto.ts 字段名

2. API 层重构
   - 重命名 deptApi.ts → groupApi.ts
   - 修改 authApi.ts 方法名和引用
   - 修改 userDeptApi.ts 引用

3. Service 层重构
   - 重命名 DeptService.ts → GroupService.ts

4. Store 层重构
   - 修改 AuthStore.ts 字段名和方法名

5. View 层重构
   - 重命名 DeptSelect.vue → GroupSelect.vue
   - 修改 UserDeptMgr.vue 引用和字段绑定
   - 修改 App.vue 引用
   - 修改 BulkQuotationMgr.vue 引用

## 七、验证清单

- [ ] 后端编译通过：`./mvnw compile`
- [ ] 后端测试通过：`./mvnw test`
- [ ] 前端类型检查通过：`npm run typecheck`
- [ ] 页面功能正常：登录、部门切换、部门授权

## 八、风险提示

### 高风险点

1. **Dept实体中的deptId字段**：该字段是指钉钉部门ID（一对一关系），建议改为 `dingDeptId` 以避免混淆
2. **UserDept实体中的deptId字段**：该字段是指 Dept 实体的 ID，需要改为 `groupId`
3. **API路径变更**：会影响前端所有调用，需要同步更新

### 不需要重命名的文件（钉钉部门）

以下文件是钉钉部门相关，**不需要重命名**：
- DingDept.java / DingDeptRepository.java / DingDeptService.java / DingDeptController.java
- DingDeptDto.java / DingDeptVo.java / DingDeptQuery.java / DingDeptConvertor.java
- LogisticsBillRequestDept.java / LogisticsBillRequestDeptRepository.java / LogisticsBillRequestDeptDto.java
- PaymentRequestLogisticsDept.java / PaymentRequestLogisticsDeptRepository.java / PaymentRequestLogisticsDeptDto.java

前端对应文件也不需要重命名：
- DingDeptDto.ts / DingDeptVo.ts / DingDeptQuery.ts
- dingDeptApi.ts / DingDeptSelect.vue
- LogisticsBillRequestDeptDto.ts / PaymentRequestLogisticsDeptDto.ts