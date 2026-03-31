# motives-erp 开发规范

## 核心原则

- **先读再写**：动手前先看相关代码与类似功能，保持风格一致
- **先 Skill 再写**：写代码前必须先看对应 Skill，禁止凭惯性开发新范式
- **避免过度设计**：不预写未来代码；能一行不拆行；如无必要不写注释
- **禁止魔法值**：使用 const、枚举、SysDictionary

## Skills 使用

**执行任务前先读取对应 Skill：**

| 任务类型 | Skill | 何时使用 |
|----------|-------|----------|
| 功能/产品设计 | `product-design` | 页面/后台方案、场景与流程、交互与信息架构（非编码） |
| 新模块开发 | `module-blueprint` | 新模块开发专用：方案设计 + 任务清单 + 落盘到 doc |
| 前端页面/组件 | `frontend-development` | Vue 3 + Element Plus 前端页面、列表页、详情页、弹窗、表单 |
| 后端实体/Service | `backend-development` | Spring Boot 后端代码：领域实体、Service、Controller、DTO |
| 代码评审 | `code-review` | 评审代码的模型设计、业务语义、分包结构与技术规范 |
| UML 图 | `uml-diagrams` | PlantUML 绘制领域模型类图、业务流程时序图、状态流转图 |

**最佳实践：**
1. **先 Skill 后写**：接到需求后先确定任务类型，读取对应 Skill
2. **跨层任务**：同时改前后端时，分别读取对应 Skill
3. **不做猜测**：表格格式化、状态比较、常量位置等以 Skill 为准

## Memory 跨会话上下文

若 Memory MCP 工具可用，优先用于跨会话存储项目上下文，避免重复询问已知信息。

### 实体类型约定

| 类型 | 用途 | 示例 |
|------|------|------|
| `Decision` | 架构/技术选型决策 | "采用简单模式+弹窗作为默认列表形态" |
| `Preference` | 用户偏好 | "前端命名用驼峰，后端用下划线" |
| `Milestone` | 项目里程碑 | "v1.0 上线，包含订单管理模块" |
| `Issue` | 已解决问题及方案 | "表格列格式化统一用 appGridFormatter" |
| `Constraint` | 技术约束 | "禁止魔法值，使用 SysDictionary" |

### 会话流程

| 阶段 | 操作 | 工具 |
|------|------|------|
| **会话开始** | 检索项目相关记忆 | `memory_search_nodes({query: "motives-erp"})` |
| **会话结束** | 更新重要信息 | `memory_create_entities` / `memory_add_observations` |

### 工具速查

| 工具 | 用途 | 示例 |
|------|------|------|
| `memory_search_nodes` | 搜索相关记忆 | `memory_search_nodes({query: "订单模块"})` |
| `memory_create_entities` | 创建新实体 | `memory_create_entities({entities: [{name, entityType, observations}]})` |
| `memory_add_observations` | 添加观察/事实 | `memory_add_observations({observations: [{entityName, contents}]})` |
| `memory_read_graph` | 查看全部记忆 | `memory_read_graph()` |

### 何时更新

每个会话结束时，若存在以下信息，主动更新 Memory：

- 新的技术决策 → 创建 `Decision` 实体
- 解决的问题及方案 → 创建 `Issue` 实体或添加 observations
- 项目里程碑达成 → 创建 `Milestone` 实体
- 用户偏好变更 → 添加到 `Preference` 实体

**不更新**：临时讨论、未确定的方案、用户明确表示不需要记录

## 项目结构

- **motives-erp-ui**：Vue 3 + Element Plus 前端
- **motives-erp-service**：Spring Boot 后端

## 重构约定

重命名类/文件/组件或移动包/目录时，使用 GitNexus MCP 工具安全执行。

**工具使用：**
- 影响分析 → `gitnexus_impact({target: "X", direction: "upstream"})`
- 执行重命名 → `gitnexus_rename({symbol_name: "old", new_name: "new", dry_run: true})`

**后端重构步骤：**
1. `mv` 目录或 IDE 重命名文件
2. 改类名
3. 全局替换 `XxxService`/`XxxController` 等引用
4. 改所有 `import`
5. 验证：`mvn compile`

**前端重构步骤：**
1. 重命名 `.vue`/`.ts` 文件
2. 改组件 `name`
3. 改路由配置中的 `path`
4. 改其他文件的 `import` 引用
5. 验证：`npm run type-check` && `npm run lint`

## GitNexus

本项目已索引为 **motives-erp**，可使用 GitNexus MCP 工具查询代码关系和影响分析。

## Always Start Here

1. **检索 Memory**（若可用）：`memory_search_nodes({query: "motives-erp"})`
2. 确定任务类型，匹配上方 Skill
3. 读取对应 Skill 的 SKILL.md
4. 按 Skill 中的工作流程和模板执行
5. **更新 Memory**（若可用且有重要信息）：记录决策、方案、里程碑

## 详细约定

核心 Skills 的详细约定、工具使用、场景方案在各 Skills 的 `references/` 目录：

- 前端约定 → `.agents/skills/frontend-development/references/`
- 后端约定 → `.agents/skills/backend-development/references/`
- 产品设计 → `.agents/skills/product-design/references/`
- 代码评审 → `.agents/skills/code-review/references/`

> 注：`uml-diagrams` 等轻量 Skills 无 references 目录，直接参见 SKILL.md。

<!-- gitnexus:start -->
# GitNexus MCP

本项目已索引为 **motives-erp**，可使用 GitNexus MCP 工具查询代码关系和影响分析。

**主要能力：**
- 架构理解 / 执行流程追踪 → `gitnexus_query` / `gitnexus_context`
- 影响分析 / 修改前评估 → `gitnexus_impact`
- 安全重命名 → `gitnexus_rename`
- API 路由映射 → `gitnexus_route_map` / `gitnexus_api_impact`

> 若提示索引过期，在终端运行 `npx gitnexus analyze` 更新。
<!-- gitnexus:end -->
