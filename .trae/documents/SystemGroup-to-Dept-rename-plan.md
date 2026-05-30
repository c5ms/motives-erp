# SystemGroup → Dept 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| SystemGroup | Dept | 实体 | 领域层 |
| SystemGroupRepository | DeptRepository | Repository | 领域层 |
| UserSystemGroup | UserDept | 实体 | 领域层 |
| UserSystemGroupRepository | UserDeptRepository | Repository | 领域层 |
| UserSystemGroupManager | UserDeptManager | Manager | 应用层 |
| SystemGroupService | DeptService | Service | 应用层 |
| UserSystemGroupService | UserDeptService | Service | 应用层 |
| SystemGroupController | DeptController | Controller | 应用层 |
| UserSystemGroupController | UserDeptController | Controller | 应用层 |
| SystemGroupConverter | DeptConverter | Converter | 应用层 |
| UserSystemGroupConverter | UserDeptConverter | Converter | 应用层 |
| SystemGroupDto | DeptDto | DTO | 应用层/前端 |
| UserSystemGroupDto | UserDeptDto | DTO | 应用层/前端 |
| SystemGroupVo | DeptVo | VO | 应用层/前端 |
| SystemGroupInfoVo | DeptInfoVo | VO | 应用层/前端 |
| SystemGroupQuery | DeptQuery | Query | 应用层/前端 |
| SystemGroupMgr.vue | DeptMgr.vue | 页面 | 前端 |
| UserSystemGroupMgr.vue | UserDeptMgr.vue | 页面 | 前端 |
| systemGroupApi.ts | deptApi.ts | API | 前端 |
| userSystemGroupApi.ts | userDeptApi.ts | API | 前端 |

## 二、文件操作清单

### 后端文件（需重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/sys/group/SystemGroup.java → Dept.java | 实体 |
| 重命名 | domain/sys/group/SystemGroupRepository.java → DeptRepository.java | Repository |
| 重命名 | domain/sys/group/UserSystemGroup.java → UserDept.java | 实体 |
| 重命名 | domain/sys/group/UserSystemGroupRepository.java → UserDeptRepository.java | Repository |
| 重命名 | application/service/SystemGroupService.java → DeptService.java | Service |
| 重命名 | application/service/UserSystemGroupService.java → UserDeptService.java | Service |
| 重命名 | application/manager/UserSystemGroupManager.java → UserDeptManager.java | Manager |
| 重命名 | application/controller/SystemGroupController.java → DeptController.java | Controller |
| 重命名 | application/controller/UserSystemGroupController.java → UserDeptController.java | Controller |
| 重命名 | application/converter/SystemGroupConverter.java → DeptConverter.java | Converter |
| 重命名 | application/converter/UserSystemGroupConverter.java → UserDeptConverter.java | Converter |
| 重命名 | application/model/dto/SystemGroupDto.java → DeptDto.java | DTO |
| 重命名 | application/model/dto/UserSystemGroupDto.java → UserDeptDto.java | DTO |
| 重命名 | application/model/vo/SystemGroupVo.java → DeptVo.java | VO |
| 重命名 | application/model/vo/SystemGroupInfoVo.java → DeptInfoVo.java | VO |
| 重命名 | application/model/query/SystemGroupQuery.java → DeptQuery.java | Query |

### 后端文件（需修改引用）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | application/service/AuthService.java | 引用更新 |
| 修改 | application/controller/AuthController.java | 引用更新 |
| 修改 | application/service/BulkQuotationService.java | 引用更新 |
| 修改 | application/manager/review/BulkQuotationReviewHandler.java | 引用更新 |
| 修改 | application/converter/DingUserConvertor.java | 引用更新 |
| 修改 | application/converter/BulkQuotationConverter.java | 引用更新 |
| 修改 | application/model/dto/DingUserDto.java | 字段更新 |

### 前端文件（需重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | application/model/dto/SystemGroupDto.ts → DeptDto.ts | DTO |
| 重命名 | application/model/dto/UserSystemGroupDto.ts → UserDeptDto.ts | DTO |
| 重命名 | application/model/vo/SystemGroupVo.ts → DeptVo.ts | VO |
| 重命名 | application/model/vo/SystemGroupInfoVo.ts → DeptInfoVo.ts | VO |
| 重命名 | application/model/query/SystemGroupQuery.ts → DeptQuery.ts | Query |
| 重命名 | application/api/systemGroupApi.ts → deptApi.ts | API |
| 重命名 | application/api/userSystemGroupApi.ts → userDeptApi.ts | API |
| 重命名 | application/view/manager/SystemGroupMgr.vue → DeptMgr.vue | 页面 |
| 重命名 | application/view/manager/UserSystemGroupMgr.vue → UserDeptMgr.vue | 页面 |

### 前端文件（需修改引用）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | application/AppDescriptor.ts | 路由配置 |
| 修改 | application/App.vue | 引用更新 |
| 修改 | application/store/AuthStore.ts | 引用更新 |
| 修改 | application/api/authApi.ts | 引用更新 |
| 修改 | application/model/dto/DingUserDto.ts | 字段更新 |
| 修改 | application/view/manager/PurchaseSampleApplicationMgr.vue | 引用更新 |

## 三、字段映射表

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| systemGroupId | deptId | 外键 | UserDept实体、DTO |
| systemGroupIds | deptIds | 数组 | DingUserDto |
| systemGroupList | deptList | 列表 | DingUserDto |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| systemGroup.save | dept.save | 保存 |
| systemGroup.getById | dept.getById | 获取 |
| systemGroup.delete | dept.delete | 删除 |
| systemGroup.query | dept.query | 查询 |
| systemGroup.listAllActive | dept.listAllActive | 列表 |
| userSystemGroup.* | userDept.* | 用户部门关联 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| sys_group | sys_dept | ALTER TABLE sys_group RENAME TO sys_dept; |
| sys_user_group | sys_user_dept | ALTER TABLE sys_user_group RENAME TO sys_user_dept; |
| system_group_id | dept_id | ALTER TABLE sys_user_dept CHANGE system_group_id dept_id BIGINT; |

## 六、执行步骤

1. 后端领域层重构（实体、Repository）
2. 后端应用层重构（Model、Converter、Service、Manager、Controller）
3. 后端引用更新（其他文件）
4. 前端 Model 层重构（DTO、VO、Query）
5. 前端 API 层重构
6. 前端 View 层重构（页面）
7. 前端引用更新（其他文件）
8. 后端测试验证
9. 前端类型检查验证

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常