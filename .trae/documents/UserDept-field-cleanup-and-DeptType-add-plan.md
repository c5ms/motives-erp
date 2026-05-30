# UserDept 废弃字段删除 + Dept 类型枚举添加计划

## 一、任务目标

1. **删除 UserDept 废弃字段**：删除 `validFrom` 和 `validTo` 两个已废弃的字段
2. **添加 Dept 类型枚举**：为 Dept 实体添加 `DeptType` 枚举字段，区分职能部门和业务部门

## 二、影响范围分析

### 2.1 删除废弃字段影响范围

| 文件                                             | 修改内容                         |
| ---------------------------------------------- | ---------------------------- |
| `domain/sys/user/UserDept.java`                | 删除 validFrom、validTo 字段及相关注解 |
| `application/model/dto/UserDeptDto.java`       | 删除 validFrom、validTo 字段      |
| `application/service/UserDeptService.java`     | 删除设置 validFrom、validTo 的代码   |
| `application/converter/UserDeptConverter.java` | 删除读取 validFrom、validTo 的代码   |
| `application/model/dto/UserDeptDto.ts`         | 删除 validFrom、validTo 字段      |
| `application/view/manager/UserDeptMgr.vue`     | 删除表单中的有效日期字段                 |

### 2.2 添加类型枚举影响范围

| 文件                                     | 修改内容                       |
| -------------------------------------- | -------------------------- |
| `domain/sys/user/DeptType.java`        | 新建枚举类（FUNCTIONAL/BUSINESS） |
| `domain/sys/user/Dept.java`            | 添加 type 字段                 |
| `application/model/dto/DeptDto.java`   | 添加 type 字段                 |
| `application/model/vo/DeptVo.java`     | 添加 type 字段                 |
| `application/model/dto/DeptDto.ts`     | 添加 type 字段                 |
| `application/model/vo/DeptVo.ts`       | 添加 type 字段                 |
| `application/view/manager/DeptMgr.vue` | 添加类型选择下拉框                  |

## 三、执行步骤

### 步骤 1：创建 DeptType 枚举类

在 `domain/sys/user/` 目录下创建 `DeptType.java`：

```java
package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainEnum;

public enum DeptType implements DomainEnum {
    FUNCTIONAL,  // 职能部门
    BUSINESS;    // 业务部门
}
```

### 步骤 2：修改 Dept 实体

添加 type 字段：

```java
@Column(name = "type", length = 20)
@Enumerated(EnumType.STRING)
private DeptType type;
```

### 步骤 3：删除 UserDept 废弃字段

从 `UserDept.java` 删除：

* `validFrom` 字段及其注解

* `validTo` 字段及其注解

* `import java.time.LocalDate;`

### 步骤 4：修改 UserDeptDto

删除 `validFrom` 和 `validTo` 字段及其 Schema 注解。

### 步骤 5：修改 UserDeptService

删除 `set` 方法中设置 validFrom、validTo 的代码：

```java
// 删除以下代码
var validFrom = dto.getValidFrom() != null ? dto.getValidFrom() : LocalDate.now();
var validTo = dto.getValidTo();
entity.setValidFrom(validFrom);
entity.setValidTo(validTo);
```

### 步骤 6：修改 UserDeptConverter

删除 `toDto` 方法中读取 validFrom、validTo 的代码：

```java
// 删除以下代码
dto.setValidFrom(entities.get(0).getValidFrom());
dto.setValidTo(entities.stream()
    .map(UserDept::getValidTo)
    .filter(java.util.Objects::nonNull)
    .findFirst()
    .orElse(null));
```

### 步骤 7：修改前端 UserDeptDto.ts

删除 `validFrom` 和 `validTo` 字段。

### 步骤 8：修改 DeptDto/DeptVo（后端）

添加 `type` 字段及 Schema 注解。

### 步骤 9：修改 DeptDto.ts/DeptVo.ts（前端）

添加 `type?: string` 字段。

### 步骤 10：修改前端页面组件

* `UserDeptMgr.vue`：删除有效日期表单字段

* `DeptMgr.vue`：添加类型选择下拉框

### 步骤 11：验证

* 后端编译：`./mvnw compile`

* 前端类型检查：`npm run typecheck`

## 四、数据库迁移

```sql
-- 为 sys_dept 表添加 type 列
ALTER TABLE sys_dept ADD COLUMN type VARCHAR(20);

-- 删除 sys_user_dept 表的废弃列
ALTER TABLE sys_user_dept DROP COLUMN valid_from;
ALTER TABLE sys_user_dept DROP COLUMN valid_to;
```

## 五、验证清单

* [ ] 后端编译通过

* [ ] 前端类型检查通过

* [ ] UserDept 废弃字段已删除

* [ ] DeptType 枚举已创建

* [ ] Dept 实体已添加 type 字段

* [ ] 前端页面已更新

