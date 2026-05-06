# ERP 开发规范

## 一、核心原则（必读）

> **重要**：以下规则为硬性约束，AI 与开发者必须严格遵守，在输出的时候要保持自己的立场，根据自己的专业知识做判断，不要迎合用户。

| 规则            | 定义                             | 正确示例 ✅                                 | 错误示例 ❌                                      |
| ------------- | ------------------------------ | -------------------------------------- | ------------------------------------------- |
| **禁止硬编码值**    | 不使用未定义的字符串/数值作为业务判断条件          | `CustomerStatus.DRAFT.name`            | `"DRAFT"`                                   |
| **公式锚点**      | 计算公式标记，中文含义而非技术变量              | `// 公式：入账金额 = 结算数量 × 开票单价`             | `// 公式：amount = qty × price`                |
| **规则锚点**      | 业务规则标记，表达"能不能做"而非"怎么做"         | `// 规则：只有草稿可提交`                        | `// 规则：计算成本`                                |
| **语义化命名**     | 业务变量名语义清晰，避免无意义缩写              | `customerCode`                         | `code1`                                     |
| **禁止无意义换行**   | 方法入参少于5个禁止换行                   | `AssertionUtils.must(condition, "错误")` | `AssertionUtils.must(condition,\n    "错误")` |
| **主入口清晰展示步骤** | 使用 `// 1. xxx` 标记区分各步骤         | `// 1. 更新出运单的状态`                       | 直接写代码无标记                                    |
| **禁止错误封装动机**  | 封装前提：一句话描述业务目的，而非"行数太多"或"多处复用" | 因"校验出货单准入条件"封装                         | 因行数多封装                                      |
| **调用处写明目的**   | 写不出"为什么要调用"则不封装，直接把代码写在这里      | `// 生成成本账供财务使用`                        | 写不出目的还封装                                    |
| **用简洁的语言回答**  | 用表格/列表/代码回答，不用大段文字分析           | 用表格                                    | 用5行文字解释                                     |

***

## 二、开发思考流程（必读）

> **重要**：开发前必须按此顺序思考，不可跳跃。

### 1. 确定目标（前后端通用）
- **业务目标**：这个功能解决什么业务问题？
- **技术目标**：需要哪些实体、接口、页面、组件？

### 2. 后台开发思考流程（见 backend-development.md）
- **建模前置** → `/m-modeling` 设计实体，确保属性拆分合理
- **职责划分** → Domain/Service/Manager 三层判断流程
- **思考代码结构** → Service（系统执行视角），Manager（业务经理视角）
- **提取函数** → 独立理解？职责单一？有复用价值？
- **详细内容**：见 `doc/backend/backend-development.md` 第一章

### 3. 前端开发思考流程（见 frontend-development.md）
- **组件设计** → 页面组件/业务组件/支持组件/单元格组件四层判断
- **Props设计** → 数据Props/事件Props/配置Props
- **状态管理** → 本地状态/全局状态/异步状态
- **API封装** → 查询/搜索/保存/删除/提交标准方法
- **详细内容**：见 `doc/frontend/frontend-development.md` 第一章

### 4. 自我审查（前后端通用）
- **检查清单**：见第五章"代码完成检查清单"
- **必须执行**：`./mvnw test` 和 `npm run typecheck`

***

## 三、系统架构

```
┌────────────────────────────────────────────────────┐
│  前端（Vue 3 + Element Plus + Vite）                │
│                                                    │
│  application/                                      │
│  ├── view/          页面视图                       │
│  │   ├── analysis/   分析报表页（概览、趋势分析）   │
│  │   ├── common/     公共组件（HeroHeader等）      │
│  │   ├── domain/     业务详情页（按模块分子目录）   │
│  │   ├── manager/    列表管理页（XxxMgr.vue）      │
│  │   └── support/    支持组件（选择器、单元格、链接）│
│  │       ├── select/  选择器组件                   │
│  │       ├── cell/    单元格渲染                   │
│  │       └── link/    链接跳转                     │
│  ├── api/           API 封装（按资源分文件）        │
│  ├── model/         DTO/Query/VO/Enums             │
│  │   ├── command/    命令对象                      │
│  │   ├── dto/        数据传输对象                  │
│  │   ├── query/      查询对象                      │
│  │   ├── vo/         视图对象                      │
│  │   └── enums/      枚举定义                      │
│  ├── dictionary/    SysDictionary、BizDictionary   │
│  ├── service/       权限判断、状态判断              │
│  ├── store/         状态管理                        │
│  ├── page/          页面/路由配置                   │
│  ├── assets/        静态资源                        │
│  └── common/        共享常量                        │
│                                                    │
│  framework/        框架层（基础设施，禁止修改）      │
│  ├── component/    通用组件                        │
│  ├── util/         Hooks + 工具类                  │
│  ├── layout/       布局组件                        │
│  └── theme/        主题配置                        │
└────────────────────────────────────────────────────┘
                         ↓ REST API
┌────────────────────────────────────────────────────┐
│  后端（Spring Boot + JPA）                          │
│                                                    │
│  application/                                      │
│  ├── controller/    REST 入口（参数校验、响应封装） │
│  ├── service/       业务用例（事务控制、权限校验）  │
│  │   └── support/   Service 层支持类               │
│  ├── manager/       封装专门业务逻辑            │
│  │   └── support/   Manager 层支持类               │
│  ├── model/         DTO/VO/Query/Command/Action    │
│  │   ├── command/   命令对象                       │
│  │   ├── dto/       数据传输对象                   │
│  │   ├── query/     查询对象                       │
│  │   └── vo/        视图对象                       │
│  ├── converter/     实体 ↔ DTO 转换                │
│  ├── infra/         应用层基础设施（所有层可调用）  │
│  ├── job/           定时任务                        │
│  ├── listener/      事件监听器                      │
│  ├── common/        应用层公共类（配置、常量）      │
│  └── actions/       操作权限定义                    │
│                                                    │
│  domain/           领域层（内部状态整理）          │
│  ├── core/         全局内核（值对象、枚举、常量）   │
│  │   ├── model/    建模基础元素（Money、CostType等）│
│  │   ├── constants/ 全局常量                      │
│  │   └── no/       编号生成器                     │
│  ├── sys/          系统模块（User、Partner等）      │
│  ├── financial/    财务模块（无领域级core）        │
│  ├── delivery/     交付模块（无领域级core）        │
│  ├── bulk/         大货模块（无领域级core）        │
│  └── ...           其他业务模块                     │
│                                                    │
│  framework/        框架层（核心基类、工具类）        │
└────────────────────────────────────────────────────┘
```

<br />

#### 后端分层

| 模块          | 职责           | ✅ 允许调用                                       | ❌ 禁止调用                                     | 禁止原因（因果锚点）                                                     |
| ----------- | ------------ | -------------------------------------------- | ------------------------------------------ | -------------------------------------------------------------- |
| Controller  | REST 入口、参数校验 | Service                                      | Repository、Manager                         | Manager 会绕过 Service 层事务控制                                      |
| Service     | 业务用例、事务控制    | Repository、Manager、Converter、Infra、Framework | EntityManager、其他 Service                   | EntityManager 绕过 Repository 的统一查询封装；Service 间循环依赖              |
| Manager     | 封装专门业务逻辑     | Repository、Domain、Infra                      | Service、EntityManager、DTO参数/返回             | 会形成 Manager → Service → Manager 循环依赖；Manager 使用领域对象，不接收/返回 DTO |
| Converter   | 数据转换         | Domain、Model、Repository、Infra、Framework      | Service、Manager、其他 Converter               | Converter 不应触发业务操作；Converter 间循环依赖                             |
| Infra       | 应用层基础设施      | Common、Framework、Domain                      | Controller、Service、Manager、Converter、Model | Infra 是底层支持，不应反向依赖应用层                                          |
| Job         | 定时任务调度       | Service、Manager、Infra                        | Repository、EntityManager                   | 应通过 Service/Manager 保持事务一致性                                    |
| Listener    | 事件监听处理       | Service、Manager、Infra                        | Repository、EntityManager                   | 应通过 Service/Manager 保持事务一致性                                    |
| Common      | 配置、常量定义      | 无                                            | 所有模块                                       | 纯配置/常量，不应有任何依赖                                                 |
| Domain      | 内部状态整理       | 无                                            | 所有应用层类                                     | Domain 是领域层，不应依赖应用层类                                           |
| domain.core | 全局建模元素       | 无                                            | 所有应用层类、所有领域上下文                             | domain.core 是底层建模基础，不应反向依赖                                     |

***

## 四、建模设计（必读前置）

> **重要**：设计业务实体前，必须先阅读建模方法论，确保属性拆分合理。

### 后台建模设计

| 场景 | 方式 | 说明 |
|------|------|------|
| **设计新实体前** | `/m-modeling 设计 xxx 实体` | 主动调用建模技能，确保属性拆分合理 |
| **评审现有模型** | `/m-modeling 评审下 xxx 模型` | 按七条铁律判定是否拆分 |
| **属性拆分争议** | `/m-modeling 分析下 xxx 属性` | 标准化判定，从经验争论变成逐条过、结果唯一 |
| **重新设计** | `/m-modeling 全面重新设计下 xxx` | 按指导手册重新建模 |

### 前端组件设计

| 场景 | 文档 | 说明 |
|------|------|------|
| **设计页面组件** | `doc/frontend/page-simple.md` | CRUD简单模式 |
| **设计业务组件** | `doc/frontend/component-development.md` | Props规范、数据同步 |
| **设计支持组件** | `doc/frontend/support-components.md` | 选择器、跨页面操作 |

***

## 五、代码完成检查清单

> **重要**：每次写完代码必须执行以下检查，确保代码质量。

### 质量检查标准

| 检查项 | 标准 |
|-------|------|
| 判断归属正确 | Domain 只操作自己属性，Manager 无 DTO，Service 无业务计算 |
| 主入口步骤清晰 | 使用 `// 1. xxx` 标记（业务步骤） |
| 封装动机正确 | 有独立业务目的 + 可独立理解 |
| 调用处写明目的 | 每个封装方法调用处有业务目的注释 |
| 锚点标记完整 | 公式用 `// 公式：xxx=xxx`，规则用 `// 规则：xxx` |
| 支持类提取合理 | 有真实复用需求 + 单一职责 + 可独立理解 |

### 执行命令

| 检查项  | 命令                  | 执行目录                | 说明              |
| ---- | ------------------- | ------------------- | --------------- |
| 后台检查 | `./mvnw test`       | motives-erp-service | **必须执行**，确保测试通过 |
| 前台检查 | `npm run typecheck` | motives-erp-ui      | **必须执行**，确保类型正确 |

***

## 六、场景索引（按开发任务导航）

### 前端开发场景

| 场景      | 文档                                      | 说明                       |
| ------- | --------------------------------------- | ------------------------ |
| **当开发前端功能** | `doc/frontend/frontend-development.md` | **开发思考流程（必读前置）** |
| 当开发简单页面 | `doc/frontend/page-simple.md`           | CRUD简单模式（主数据管理）          |
| 当开发复杂页面 | `doc/frontend/page-advanced.md`         | 列表+详情/详情页/卡片列表           |
| 当开发子组件  | `doc/frontend/component-development.md` | 行编辑模式/Props规范/单元格组件      |
| 当开发支持组件 | `doc/frontend/support-components.md`    | 选择器/跨页面操作                |
| 当开发数据层  | `doc/frontend/data-layer.md`            | API封装/DTO定义/列格式化/字典规范    |
| 当实现操作模式 | `doc/frontend/operations.md`            | 复制操作/多状态流转/按钮权限控制        |
| 当使用框架工具 | `doc/frontend/framework-tools.md`       | Hooks(11)/组件(16)/工具类(12) |
| 当遇到前端问题 | `doc/frontend/common-patterns.md`       | 速查表                      |

### 后端开发场景

| 场景          | 文档                                   | 说明                            |
| ----------- | ------------------------------------ | ----------------------------- |
| **当开发后台功能** | `doc/backend/backend-development.md` | **开发思考流程（必读前置）** + 三层职责/判断流程/核心规则 |
| 当创建实体       | `doc/backend/entity.md`              | 定义领域实体/字段映射/枚举定义              |
| 当开发REST API | `doc/backend/controller.md`          | Controller层开发/参数校验/响应封装       |
| 当定义Model    | `doc/backend/model.md`               | DTO/VO/Query/Command/Action定义 |
| 当做DTO转换     | `doc/backend/converter.md`           | 实体↔DTO转换/MapStruct使用          |
| 当开发查询接口     | `doc/backend/query.md`               | 动态查询构建/Specification规范        |
| 当写注释        | `doc/backend/comment-conventions.md` | 分层注释规范和检查清单                   |
| 当需要确定技术手段   | `doc/backend/common-patterns.md`     | 事务控制/实体操作/常见错误                |

***

<!-- gitnexus:start -->

# GitNexus — Code Intelligence

This project is indexed by GitNexus as **motives-erp** (25886 symbols, 61548 relationships, 300 execution flows). Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

> If any GitNexus tool warns the index is stale, run `npx gitnexus analyze` in terminal first.

## Always Do

- **MUST run impact analysis before editing any symbol.** Before modifying a function, class, or method, run `gitnexus_impact({target: "symbolName", direction: "upstream"})` and report the blast radius (direct callers, affected processes, risk level) to the user.
- **MUST run** **`gitnexus_detect_changes()`** **before committing** to verify your changes only affect expected symbols and execution flows.
- **MUST warn the user** if impact analysis returns HIGH or CRITICAL risk before proceeding with edits.
- When exploring unfamiliar code, use `gitnexus_query({query: "concept"})` to find execution flows instead of grepping. It returns process-grouped results ranked by relevance.
- When you need full context on a specific symbol — callers, callees, which execution flows it participates in — use `gitnexus_context({name: "symbolName"})`.

## Never Do

- NEVER edit a function, class, or method without first running `gitnexus_impact` on it.
- NEVER ignore HIGH or CRITICAL risk warnings from impact analysis.
- NEVER rename symbols with find-and-replace — use `gitnexus_rename` which understands the call graph.
- NEVER commit changes without running `gitnexus_detect_changes()` to check affected scope.

## Resources

| Resource                                     | Use for                                  |
| -------------------------------------------- | ---------------------------------------- |
| `gitnexus://repo/motives-erp/context`        | Codebase overview, check index freshness |
| `gitnexus://repo/motives-erp/clusters`       | All functional areas                     |
| `gitnexus://repo/motives-erp/processes`      | All execution flows                      |
| `gitnexus://repo/motives-erp/process/{name}` | Step-by-step execution trace             |

## CLI

| Task                                         | Read this skill file                                        |
| -------------------------------------------- | ----------------------------------------------------------- |
| Understand architecture / "How does X work?" | `.claude/skills/gitnexus/gitnexus-exploring/SKILL.md`       |
| Blast radius / "What breaks if I change X?"  | `.claude/skills/gitnexus/gitnexus-impact-analysis/SKILL.md` |
| Trace bugs / "Why is X failing?"             | `.claude/skills/gitnexus/gitnexus-debugging/SKILL.md`       |
| Rename / extract / split / refactor          | `.claude/skills/gitnexus/gitnexus-refactoring/SKILL.md`     |
| Tools, resources, schema reference           | `.claude/skills/gitnexus/gitnexus-guide/SKILL.md`           |
| Index, status, clean, wiki CLI commands      | `.claude/skills/gitnexus/gitnexus-cli/SKILL.md`             |

<!-- gitnexus:end -->
