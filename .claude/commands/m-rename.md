***

## description: 实体重命名重构（跨前后端全链路）。用法：/m-rename <原实体名> <新实体名>

将 `$1` 重命名为 `$2`，覆盖后端领域层、应用层、前端UI层全链路。

***

## 前置条件

- 已阅读 AGENTS.md 分层架构约束
- 已阅读相关开发规范文档
- 理解项目技术栈：Spring Boot + JPA（后端）、Vue 3 + Element Plus（前端）

***

## 阶段一：影响范围分析

### 1.1 后端领域层扫描

| 扫描项         | 搜索模式           | 说明                        |
| ----------- | -------------- | ------------------------- |
| 实体类         | `class $1`     | 领域实体定义                    |
| 值对象         | `$1` 字段引用      | 嵌入式值对象                    |
| 枚举          | `$1` 相关枚举      | 状态/类型枚举                   |
| Repository  | `$1Repository` | 数据访问层                     |
| 领域服务        | `$1` 引用        | 领域服务中的使用                  |
| **数据库字段映射** | `@Column.*$1`  | **@Column注解中的name属性（关键）** |
| **数据库表映射**  | `@Table.*$1`   | **@Table注解中的name属性**      |

### 1.2 后端应用层扫描

| 扫描项               | 搜索模式                      | 说明                      |
| ----------------- | ------------------------- | ----------------------- |
| Controller        | `$1Controller`            | REST API 入口             |
| Service           | `$1Service`               | 业务用例                    |
| Manager           | `$1Manager`               | 跨模块协调                   |
| Converter         | `$1Converter`             | DTO 转换                  |
| DTO               | `$1Dto`                   | 数据传输对象                  |
| VO                | `$1Vo`                    | 视图对象                    |
| Command           | `$1Command`               | 命令对象                    |
| Query             | `$1Query`                 | 查询对象                    |
| **Repository方法名** | `findBy$1` / `existsBy$1` | **Repository查询方法名（关键）** |
| **JPQL查询**        | `$1.` / `:$1`             | **JPQL语句中的实体引用**        |
| **注释引用**          | `$1`                      | **代码注释、API文档描述**        |

### 1.3 前端UI层扫描

| 扫描项       | 搜索模式                        | 说明                     |
| --------- | --------------------------- | ---------------------- |
| API       | `$1Api.ts`                  | API 封装                 |
| DTO       | `$1Dto.ts`                  | TypeScript 接口          |
| Vue组件     | `$1*.vue`                   | 页面/组件                  |
| 枚举        | `$1*.ts`                    | 枚举定义                   |
| 路由        | `$1` 路由配置                   | 页面路由                   |
| **路由常量**  | `$1_mgr` / `kebab-case($1)` | **SystemPages常量名（关键）** |
| **路由路径**  | `/$1Mgr`                    | **路由路径字符串**            |
| **CSS类名** | `.$1-`                      | **CSS类名（关键）**          |

### 1.4 跨模块影响扫描（必须）

| 扫描模式                   | 影响范围                  |
| ---------------------- | --------------------- |
| `kebab-case($1-*`      | Vue 模板中的组件引用          |
| `props.$1`             | 组件 script 中的 props 引用 |
| `defineProps`          | Props 接口定义与使用一致性      |
| `.receiptId` / `.$1Id` | DTO/VO 中的字段绑定         |
| `const.* = props.`     | computed 中的字段引用       |

***

## 阶段二：重构计划制定

### 2.1 输出重构计划文档

创建 `.trae/documents/$1-rename-plan.md`，包含：

```markdown
# $1 → $2 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| ... | ... | ... | ... |

## 二、文件操作清单

### 后端文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | ... | ... |
| 修改 | ... | ... |

### 前端文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | ... | ... |
| 修改 | ... | ... |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| receiptId | $2Id | 外键 | Props/Params |
| receiptNo | $2No | 编号 | Props/Display |
| receiptStatus | $2Status | 状态 | Props/Condition |
| receiptBatchDate | $2BatchDate | 日期 | Props/Display |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| ... | ... | ... |

## 五、数据库变更（关键）

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| ... | ... | ... |

## 六、执行步骤

1. ...
2. ...

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 全局搜索无残留（关键）
- [ ] 页面功能正常
```

### 2.2 用户确认

使用 **AskUserQuestion** 确认计划：

> "重构计划已生成，是否开始执行？"

***

## 阶段三：后端重构执行

### 3.1 领域层重构

执行顺序（严格按依赖关系）：

1. **实体类重命名**
   - 文件重命名
   - 类名修改
   - 构造函数名修改
   - `@Entity` 名称属性更新
2. **数据库字段映射修改（关键）**
   - `@Column(name = "snake_case($1)_id")` → `@Column(name = "snake_case($2)_id")`
   - `@Table(name = "snake_case($1)")` → `@Table(name = "snake_case($2)")`
   - 外键字段名修改：`$1Id` → `$2Id`
   - 关联实体字段名修改
3. **Repository 重命名**
   - 文件重命名
   - 接口名修改
   - **方法名修改（关键）**：`findBy$1Id` → `findBy$2Id`
   - **方法名修改**：`existsBy$1Id` → `existsBy$2Id`
   - **JPQL 查询更新**：`$1.id` → `$2.id`
4. **关联实体更新**
   - 外键字段重命名
   - `@ManyToOne`/`@OneToMany` 映射更新
   - 关联方法重命名

### 3.2 应用层重构

执行顺序：

1. **Model 层**（DTO/VO/Command/Query）
   - 文件重命名
   - 类名修改
   - 字段名修改（保持语义一致性）
   - 引用类型更新
2. **Converter 层**
   - 文件重命名
   - 类名修改
   - MapStruct 映射更新
   - 字段映射更新
   - **Repository引用更新**：`$1Repository` → `$2Repository`
3. **Service 层**
   - 文件重命名
   - 类名修改
   - 方法签名更新
   - 内部引用更新
   - **Repository方法调用更新**：`findBy$1Id` → `findBy$2Id`
4. **Manager 层**
   - 文件重命名（如存在）
   - 类名修改
   - 跨模块引用更新
   - **实体字段访问更新**：`get$1Id()` → `get$2Id()`
5. **Controller 层**
   - 文件重命名
   - 类名修改
   - API 路径更新
   - 参数/返回类型更新
   - **Service方法调用更新**

### 3.3 其他组件更新

- **Job/Listener**：更新引用
- **Infra 层**：更新引用
- **测试类**：更新引用和断言
- **注释更新（关键）**：代码注释、API文档描述中的 `$1` 引用

***

## 阶段四：前端重构执行

### 4.1 Model 层重构

执行顺序：

1. **DTO/VO 接口**
   - 文件重命名
   - 接口名修改
   - 字段名修改（与后端保持一致）
2. **枚举定义**
   - 文件重命名
   - 枚举名修改
3. **Query/Command 对象**
   - 文件重命名
   - 类型更新

### 4.2 API 层重构

- 文件重命名
- API 方法名更新
- URL 路径更新
- 参数/返回类型更新

### 4.3 View 层重构

执行顺序：

1. **页面组件重命名**
   - 文件重命名
2. **模板中组件引用检查**（关键）
   - 全局搜索 kebab-case 组件名：`` `$1-xxx` ``
   - 替换为新命名：`` `$2-xxx` ``
   - 示例：`material-purchase-receipt-items` → `material-receipt-items`
3. **Props 接口一致性检查**（关键）
   - 检查子组件 `defineProps` 定义
   - 确保 prop 名称与父组件传递的属性名一致
   - 示例：`receiptId` 而非 `materialReceiptId`
4. **Script 中字段绑定检查**（关键）
   - 检查 `props.$1Id` 引用
   - 检查 `row.$1Id` 在模板中的使用
   - 检查 computed 中的字段名引用
   - 跨组件数据流中的字段映射
5. **事件处理更新**
   - `@click` / `@success` 等事件绑定
6. **CSS类名更新（关键）**
   - 搜索 `.$1-` 样式类名
   - 替换为 `.$2-` 样式类名
   - 更新模板中的class绑定

### 4.4 路由配置更新（关键）

- **路由路径更新**：`/$1Mgr` → `/$2Mgr`
- **组件引用更新**
- **SystemPages常量更新**：`$1_mgr` → `$2_mgr`
- **路由name更新**

***

## 阶段五：验证与修复

### 5.1 全局搜索验证（关键，必须执行）

**在完成所有修改后，立即执行全局搜索验证：**

```bash
# 后端搜索
grep -rn "$1" motives-erp-service/src/main/java/

# 前端搜索
grep -rn "$1" motives-erp-ui/src/
```

**搜索重点：**

- 字符串字面量
- 注解属性值
- 注释内容
- CSS类名
- 路由路径

**如果发现残留，立即修复！**

### 5.2 后端验证

```bash
cd motives-erp-service
./mvnw compile
./mvnw test
```

### 5.3 前端验证

```bash
cd motives-erp-ui
npm run typecheck
```

### 5.4 运行时验证

1. 启动后端服务
2. 启动前端开发服务器
3. 打开页面验证功能

### 5.5 编译错误修复

常见错误模式：

| 错误类型                                  | 原因                | 修复方式                   |
| ------------------------------------- | ----------------- | ---------------------- |
| Cannot find symbol                    | 引用未更新             | 全局搜索替换                 |
| PropertyReferenceException            | Repository 方法名未更新 | 更新方法名                  |
| 类型不匹配                                 | DTO 字段名不一致        | 统一字段名                  |
| SQL 语法错误                              | JPQL 中的实体名未更新     | 更新 JPQL                |
| TS2339: Property 'xxx' does not exist | Props/字段引用错误      | 检查 `defineProps` 和字段绑定 |
| 数据库字段不存在                              | @Column注解未更新      | 更新数据库字段映射              |

***

## 阶段六：数据库迁移

### 6.1 生成迁移脚本

```sql
-- 表重命名
ALTER TABLE old_table_name RENAME TO new_table_name;

-- 列重命名（关键）
ALTER TABLE related_table CHANGE old_column_id new_column_id BIGINT;
ALTER TABLE related_table CHANGE old_column_no new_column_no VARCHAR(50);

-- 外键约束更新（如需要）
ALTER TABLE related_table DROP FOREIGN KEY fk_old;
ALTER TABLE related_table ADD CONSTRAINT fk_new FOREIGN KEY (new_column_id) REFERENCES new_table_name(id);
```

### 6.2 迁移注意事项

- 生产环境迁移需 DBA 审核
- 大表重命名需考虑锁表时间
- 外键约束需先删除再重建
- 索引需同步更新
- **所有关联表的外键字段都需要重命名**

***

## 关键约束

### 命名一致性原则

| 层级         | 命名规则                    | 示例                        |
| ---------- | ----------------------- | ------------------------- |
| 领域实体       | $2                      | MaterialReceipt           |
| Repository | $2Repository            | MaterialReceiptRepository |
| Service    | $2Service               | MaterialReceiptService    |
| Controller | $2Controller            | MaterialReceiptController |
| DTO        | $2Dto                   | MaterialReceiptDto        |
| VO         | $2Vo                    | MaterialReceiptVo         |
| 前端 DTO     | $2Dto                   | MaterialReceiptDto        |
| API 文件     | $2Api                   | materialReceiptApi        |
| **数据库字段**  | **snake\_case($2)\_id** | **material\_receipt\_id** |

### Props 命名规范（关键）

| 场景      | 命名规则       | 示例                                |
| ------- | ---------- | --------------------------------- |
| 组件 prop | 简短语义名      | `receiptId` ❌ `materialReceiptId` |
| 父组件传值   | kebab-case | `:receipt-id`                     |
| DTO 字段  | 语义前缀       | `materialReceiptId`               |

### 字段命名一致性

- 外键字段：`$2Id`（如 `materialReceiptId`）
- 编号字段：`$2No`（如 `materialReceiptNo`）
- 状态字段：`$2Status`（如 `materialReceiptStatus`）
- **数据库字段**：`snake_case($2)_id`（如 `material_receipt_id`）

### API 路径规范

- 驼峰转点分隔：`materialReceipt.list`、`materialReceipt.add`
- 保持与实体名对应：`/$2.xxx`

***

## 绝对约束

- **全链路覆盖**：必须覆盖后端领域层、应用层、前端UI层
- **数据库字段映射**：必须修改 @Column/@Table 注解中的name属性
- **Repository方法名**：必须修改 findByXxx、existsByXxx 等方法名
- **前端路由常量**：必须修改 SystemPages 常量和路由路径
- **CSS类名**：必须修改样式类名
- **注释更新**：必须更新代码注释和API文档描述
- **全局搜索验证**：完成后必须执行全局搜索验证无残留
- **组件层覆盖**：必须覆盖 Props/模板/字段绑定（60%的问题在此）
- **命名一致性**：前后端命名必须保持语义一致
- **编译验证**：每次修改后必须验证编译通过
- **增量提交**：按阶段提交，便于回滚
- **用户确认**：计划变更需用户确认
- **数据库安全**：迁移脚本需审核后执行

***

## 输出

完成后输出：

1. 重构计划文档路径
2. 修改文件统计
3. 验证结果（包括全局搜索结果）
4. 数据库迁移脚本路径（如需要）

