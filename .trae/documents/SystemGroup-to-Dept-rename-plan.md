# SystemGroup → Dept 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| SystemGroup | Dept | 领域实体 | 后端领域层 |
| SystemGroupRepository | DeptRepository | Repository | 后端领域层 |
| UserSystemGroup | UserDept | 关联实体 | 后端领域层 |
| UserSystemGroupRepository | UserDeptRepository | Repository | 后端领域层 |
| SystemGroupService | DeptService | Service | 后端应用层 |
| SystemGroupController | DeptController | Controller | 后端应用层 |
| SystemGroupConverter | DeptConverter | Converter | 后端应用层 |
| SystemGroupDto | DeptDto | DTO | 后端应用层/前端 |
| SystemGroupVo | DeptVo | VO | 后端应用层/前端 |
| SystemGroupInfoVo | DeptInfoVo | VO | 后端应用层/前端 |
| SystemGroupQuery | DeptQuery | Query | 后端应用层/前端 |
| UserSystemGroupService | UserDeptService | Service | 后端应用层 |
| UserSystemGroupController | UserDeptController | Controller | 后端应用层 |
| UserSystemGroupConverter | UserDeptConverter | Converter | 后端应用层 |
| UserSystemGroupDto | UserDeptDto | DTO | 后端应用层/前端 |
| systemGroupApi | deptApi | API | 前端 |
| userSystemGroupApi | userDeptApi | API | 前端 |
| SystemGroupMgr | DeptMgr | Vue组件 | 前端 |
| UserSystemGroupMgr | UserDeptMgr | Vue组件 | 前端 |

## 二、文件操作清单

### 后端文件（需重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/sys/group/SystemGroup.java → domain/sys/group/Dept.java | 领域实体 |
| 重命名 | domain/sys/group/SystemGroupRepository.java → domain/sys/group/DeptRepository.java | Repository |
| 重命名 | domain/sys/group/UserSystemGroup.java → domain/sys/group/UserDept.java | 关联实体 |
| 重命名 | domain/sys/group/UserSystemGroupRepository.java → domain/sys/group/UserDeptRepository.java | Repository |
| 重命名 | application/service/SystemGroupService.java → application/service/DeptService.java | Service |
| 重命名 | application/controller/SystemGroupController.java → application/controller/DeptController.java | Controller |
| 重命名 | application/converter/SystemGroupConverter.java → application/converter/DeptConverter.java | Converter |
| 重命名 | application/model/dto/SystemGroupDto.java → application/model/dto/DeptDto.java | DTO |
| 重命名 | application/model/vo/SystemGroupVo.java → application/model/vo/DeptVo.java | VO |
| 重命名 | application/model/vo/SystemGroupInfoVo.java → application/model/vo/DeptInfoVo.java | VO |
| 重命名 | application/model/query/SystemGroupQuery.java → application/model/query/DeptQuery.java | Query |
| 重命名 | application/service/UserSystemGroupService.java → application/service/UserDeptService.java | Service |
| 重命名 | application/controller/UserSystemGroupController.java → application/controller/UserDeptController.java | Controller |
| 重命名 | application/converter/UserSystemGroupConverter.java → application/converter/UserDeptConverter.java | Converter |
| 重命名 | application/model/dto/UserSystemGroupDto.java → application/model/dto/UserDeptDto.java | DTO |

### 后端文件（需修改引用）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | application/service/AuthService.java | 更新 SystemGroup 相关引用 |
| 修改 | application/controller/AuthController.java | 更新 SystemGroupDto 引用 |
| 修改 | application/model/dto/DingUserDto.java | 更新字段名 systemGroupIds → deptIds 等 |
| 修改 | application/converter/DingUserConvertor.java | 更新 SystemGroup 相关引用 |
| 修改 | application/manager/review/BulkQuotationReviewHandler.java | 更新 SystemGroup 相关引用 |
| 修改 | application/converter/BulkQuotationConverter.java | 更新 SystemGroup 相关引用 |

### 前端文件（需重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | application/api/systemGroupApi.ts → application/api/deptApi.ts | API |
| 重命名 | application/model/dto/SystemGroupDto.ts → application/model/dto/DeptDto.ts | DTO |
| 重命名 | application/model/vo/SystemGroupVo.ts → application/model/vo/DeptVo.ts | VO |
| 重命名 | application/model/vo/SystemGroupInfoVo.ts → application/model/vo/DeptInfoVo.ts | VO |
| 重命名 | application/model/query/SystemGroupQuery.ts → application/model/query/DeptQuery.ts | Query |
| 重命名 | application/model/dto/UserSystemGroupDto.ts → application/model/dto/UserDeptDto.ts | DTO |
| 重命名 | application/api/userSystemGroupApi.ts → application/api/userDeptApi.ts | API |
| 重命名 | application/view/manager/SystemGroupMgr.vue → application/view/manager/DeptMgr.vue | 页面组件 |
| 重命名 | application/view/manager/UserSystemGroupMgr.vue → application/view/manager/UserDeptMgr.vue | 页面组件 |

### 前端文件（需修改引用）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | application/store/AuthStore.ts | 更新 SystemGroupDto 引用 |
| 修改 | application/api/authApi.ts | 更新 SystemGroupDto 引用 |
| 修改 | application/App.vue | 更新 systemGroupList 引用 |
| 修改 | application/AppDescriptor.ts | 更新组件引用和路由配置 |
| 修改 | application/model/dto/DingUserDto.ts | 更新字段名 systemGroupIds → deptIds 等 |
| 修改 | application/view/manager/PurchaseSampleApplicationMgr.vue | 更新 displaySystemGroupName 引用 |
| 修改 | application/common/SystemPages.ts | 更新页面名称常量 |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| systemGroupId | deptId | 外键 | UserSystemGroup/DingUserDto |
| systemGroupIds | deptIds | 外键列表 | UserSystemGroupDto/DingUserDto |
| systemGroups | depts | 关联对象列表 | UserSystemGroupDto/DingUserDto |
| systemGroupNames | deptNames | 名称列表 | DingUserDto |
| systemGroupValidFrom | deptValidFrom | 日期 | DingUserDto |
| systemGroupValidTo | deptValidTo | 日期 | DingUserDto |
| systemGroupList | deptList | 列表 | AuthStore |
| systemGroupCode | deptCode | 编号 | AuthController/AuthStore |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| systemGroup.save | dept.save | 保存 |
| systemGroup.getById | dept.getById | 获取单个 |
| systemGroup.delete | dept.delete | 删除 |
| systemGroup.query | dept.query | 分页查询 |
| systemGroup.listAllActive | dept.listAllActive | 获取所有活跃 |
| userSystemGroup.set | userDept.set | 设置用户架构 |
| userSystemGroup.getByUserId | userDept.getByUserId | 按用户ID获取 |
| userSystemGroup.delete | userDept.delete | 删除用户架构 |
| auth.listSystemGroups | auth.listDepts | 列出用户可选架构 |
| auth.switchSystemGroup | auth.switchDept | 切换架构 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| sys_group | sys_dept | ALTER TABLE sys_group RENAME TO sys_dept; |
| sys_user_group | sys_user_dept | ALTER TABLE sys_user_group RENAME TO sys_user_dept; |
| system_group_id | dept_id | ALTER TABLE sys_user_dept CHANGE system_group_id dept_id BIGINT NOT NULL; |

## 六、执行步骤

1. **后端领域层重构**
   - 重命名 SystemGroup.java → Dept.java
   - 更新实体类名、构造函数、@Entity 注解
   - 重命名 SystemGroupRepository.java → DeptRepository.java
   - 更新 Repository 接口名和方法返回类型
   - 重命名 UserSystemGroup.java → UserDept.java
   - 更新字段名 systemGroupId → deptId
   - 重命名 UserSystemGroupRepository.java → UserDeptRepository.java
   - 更新 JPQL 查询中的实体名

2. **后端应用层重构**
   - 重命名 DTO/VO/Query 文件并更新类名和字段名
   - 重命名 Converter 文件并更新引用
   - 重命名 Service 文件并更新引用和方法签名
   - 重命名 Controller 文件并更新 API 路径
   - 修改其他引用文件（AuthService、DingUserDto 等）

3. **前端 Model 层重构**
   - 重命名 DTO/VO/Query TypeScript 文件
   - 更新接口名和字段名

4. **前端 API 层重构**
   - 重命名 API 文件
   - 更新 API 方法名和 URL 路径

5. **前端 View 层重构**
   - 重命名 Vue 组件文件
   - 更新组件内的引用和字段绑定
   - 更新 AppDescriptor.ts 路由配置
   - 更新 SystemPages.ts 常量

6. **验证**
   - 后端编译：./mvnw compile
   - 后端测试：./mvnw test
   - 前端类型检查：npm run typecheck

7. **数据库迁移**
   - 执行迁移脚本（生产环境需 DBA 审核）

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
- [ ] API 调用正常
- [ ] 数据库迁移完成

## 八、风险提示

1. **API 路径变更**：前端所有调用 systemGroup.* 的 API 需同步更新
2. **字段名变更**：DingUserDto 中的 systemGroupIds 等字段被多处引用，需全局替换
3. **AuthStore 状态**：systemGroupList 状态变更会影响 App.vue 的下拉切换功能
4. **数据库迁移**：生产环境需先备份数据，大表重命名需考虑锁表时间