# ERP 开发规范

## 一、核心原则（必读）

> **重要**：以下规则为硬性约束，AI 与开发者必须严格遵守。

### 1. 代码规范（量化标准）

| 规则 | 明确定义 | 验收标准 | 示例 |
|-----|---------|---------|------|
| **禁止硬编码值** | 不使用未定义的字符串/数值作为业务判断条件 | 所有状态/类型判断使用枚举或 SysDictionary | ✅ `status === CustomerStatus.DRAFT.name` <br> ❌ `status === "DRAFT"` |
| **注释规范** | 只注释复杂业务逻辑，避免冗余注释 | 注释只用于业务逻辑说明 | ✅ `// 含税金额 = 不含税价 × (1 + 税率)` <br> ❌ `// 循环遍历列表` |
| **语义化命名** | 业务变量名语义清晰，避免无意义缩写 | 变量名能表达业务含义 | ✅ `customerCode` <br> ❌ `code1` |

### 2. 输出规范

| 规则 | 说明 |
|-----|------|
| **简洁输出** | 优先使用符号、表格、列表、代码片段回答 |
| **禁止冗余** | 不添加"以下是内容"等前缀/后缀 |

---

## 二、系统架构（理解系统设计意图）

### 技术栈

| 层 | 技术 | 说明 |
|---|------|------|
| 前端框架 | Vue 3 + Element Plus + Vite | 组合式 API、企业级 UI |
| 后端框架 | Spring Boot + JPA | 领域模型驱动、懒加载 |
| 数据库 | MySQL | 稳定、索引性能好 |

### 分层架构图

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
│  │   └── support/    支持组件（选择器、对话框）     │
│  ├── api/           API 封装（按资源分文件）        │
│  ├── model/         DTO/Query/VO/Enums             │
│  ├── dictionary/    SysDictionary、BizDictionary   │
│  └── common/        共享常量                        │
│                                                    │
│  framework/        框架层（基础设施，禁止修改）      │
│  ├── component/    通用组件                        │
│  ├── util/         Hooks + 工具类                  │
│  └── layout/       布局组件                        │
└────────────────────────────────────────────────────┘
                         ↓ REST API
┌────────────────────────────────────────────────────┐
│  后端（Spring Boot + JPA）                          │
│                                                    │
│  application/                                      │
│  ├── controller/    REST 入口（参数校验、响应封装） │
│  ├── service/       业务用例（事务控制、权限校验）  │
│  │   └── manager/   跨模块协调（复杂业务流程）      │
│  ├── model/         DTO/VO/Query/Command/Action    │
│  ├── converter/     实体 ↔ DTO 转换                │
│  └── actions/       操作权限定义                    │
│                                                    │
│  domain/           领域层（业务实体、业务规则）      │
│  ├── sys/          系统模块（User、Role、Dept等）   │
│  ├── shared/       共享模块（枚举、常量、值对象）   │
│  ├── ...           其他业务模块（可新增）           │
│                                                    │
│  framework/        框架层（核心基类、工具类）        │
└────────────────────────────────────────────────────┘
```

### 分层职责与依赖规则

#### 前端分层

| 模块 | 职责 | ✅ 允许调用 | ❌ 禁止调用 | 禁止原因（因果锚点） |
|-----|------|----------|----------|---------------------|
| View | 页面渲染、用户交互 | Service、Api、Model、Framework | apiClient（应通过 Api） | Api 层封装 HTTP 请求，View 不应绕过 |
| Service | 权限判断、状态判断 | Model、Framework/Checks | Api、View | Service 只做判断逻辑，不应触发 API 请求 |
| Api | HTTP 请求封装 | apiClient、Model | View、Service | Api 是被调用方，不应反向调用 |
| Model | 纯数据定义（DTO/VO/Enums） | 无 | Api、View、Service | Model 是数据定义，不应触发任何操作 |
| Dictionary | 纯数据定义（字典） | 无 | Api、View、Service | Dictionary 是数据定义，不应触发任何操作 |
| Framework | 基础设施（组件、Hooks、工具） | 无 | Application 层 | Framework 是底层，不应反向依赖 Application |

#### support 目录规范

| 目录 | 用途 | 文件命名 |
|------|------|---------|
| `select/` | 选择器组件 | `XxxSelect.vue` + `XxxSelectWindow.vue` |
| `cell/` | 单元格渲染 | `XxxCell.vue` |
| `link/` | 链接跳转 | `XxxLink.vue` |

- ✅ 按组件类型放文件，不按业务模块
- ❌ 禁止在 support 下建业务子目录（如 `equipment/`、`material/`）

#### 后端分层

| 模块 | 职责 | ✅ 允许调用 | ❌ 禁止调用 | 禁止原因（因果锚点） |
|-----|------|----------|----------|---------------------|
| Controller | REST 入口、参数校验 | Service | Repository、Manager | Repository 会绕过 Service 的业务校验和事务控制 |
| Service | 业务用例、事务控制 | Repository、Manager、Converter | EntityManager、其他 Service | EntityManager 会绕过 Repository 的统一查询封装；其他 Service 会导致循环依赖 |
| Manager | 跨模块协调、复杂流程 | Repository、Domain | Service、EntityManager | 会形成 Manager → Service → Manager 循环依赖 |
| Converter | 数据转换 | Domain、Model、Repository | Service、Manager、Converter | Converter 可访问 Repository 补平关联数据，但不应触发业务操作 |
| Domain | 业务实体、业务规则 | 无 | 所有应用层类 | Domain 是领域层，不应依赖应用层类 |

---

## 三、场景索引（按开发任务导航）

### 前端开发场景

| 场景 | 文档 | 说明 |
|------|------|------|
| 简单页面 | `doc/frontend/page-simple.md` | CRUD简单模式（主数据管理） |
| 复杂页面 | `doc/frontend/page-advanced.md` | 列表+详情/详情页/卡片列表（业务单据） |
| 子组件开发 | `doc/frontend/component-development.md` | 行编辑模式/Props规范/单元格组件 |
| 支持组件 | `doc/frontend/support-components.md` | 选择器/跨页面操作 |
| 数据层 | `doc/frontend/data-layer.md` | API封装/DTO定义/列格式化/字典规范 |
| 操作模式 | `doc/frontend/operations.md` | 复制操作/多状态流转/按钮权限控制 |
| 框架工具 | `doc/frontend/framework-tools.md` | Hooks(11)/组件(16)/工具类(12) |
| 常见问题 | `doc/frontend/common-patterns.md` | 速查表 |

### 后端开发场景

| 场景 | 文档 | 说明 |
|------|------|------|
| 创建实体 | `doc/backend/entity.md` | 定义领域实体/字段映射/枚举定义 |
| 业务用例 | `doc/backend/service.md` | Service层开发/事务控制/权限校验 |
| REST API | `doc/backend/controller.md` | Controller层开发/参数校验/响应封装 |
| 定义 Model | `doc/backend/model.md` | DTO/VO/Query/Command/Action定义 |
| DTO 转换 | `doc/backend/converter.md` | 实体↔DTO转换/MapStruct使用 |
| 跨模块协调 | `doc/backend/manager.md` | Manager层开发/复杂业务流程协调 |
| 查询接口 | `doc/backend/query.md` | 动态查询构建/Specification规范 |
| 常见问题 | `doc/backend/common-patterns.md` | 事务控制/实体操作/常见错误 |

---

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **motives-erp** (15430 symbols, 41500 relationships, 300 execution flows). Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

> If any GitNexus tool warns the index is stale, run `npx gitnexus analyze` in terminal first.

## Always Do

- **MUST run impact analysis before editing any symbol.** Before modifying a function, class, or method, run `gitnexus_impact({target: "symbolName", direction: "upstream"})` and report the blast radius (direct callers, affected processes, risk level) to the user.
- **MUST run `gitnexus_detect_changes()` before committing** to verify your changes only affect expected symbols and execution flows.
- **MUST warn the user** if impact analysis returns HIGH or CRITICAL risk before proceeding with edits.
- When exploring unfamiliar code, use `gitnexus_query({query: "concept"})` to find execution flows instead of grepping. It returns process-grouped results ranked by relevance.
- When you need full context on a specific symbol — callers, callees, which execution flows it participates in — use `gitnexus_context({name: "symbolName"})`.

## When Debugging

1. `gitnexus_query({query: "<error or symptom>"})` — find execution flows related to the issue
2. `gitnexus_context({name: "<suspect function>"})` — see all callers, callees, and process participation
3. `READ gitnexus://repo/motives-erp/process/{processName}` — trace the full execution flow step by step
4. For regressions: `gitnexus_detect_changes({scope: "compare", base_ref: "main"})` — see what your branch changed

## When Refactoring

- **Renaming**: MUST use `gitnexus_rename({symbol_name: "old", new_name: "new", dry_run: true})` first. Review the preview — graph edits are safe, text_search edits need manual review. Then run with `dry_run: false`.
- **Extracting/Splitting**: MUST run `gitnexus_context({name: "target"})` to see all incoming/outgoing refs, then `gitnexus_impact({target: "target", direction: "upstream"})` to find all external callers before moving code.
- After any refactor: run `gitnexus_detect_changes({scope: "all"})` to verify only expected files changed.

## Never Do

- NEVER edit a function, class, or method without first running `gitnexus_impact` on it.
- NEVER ignore HIGH or CRITICAL risk warnings from impact analysis.
- NEVER rename symbols with find-and-replace — use `gitnexus_rename` which understands the call graph.
- NEVER commit changes without running `gitnexus_detect_changes()` to check affected scope.

## Tools Quick Reference

| Tool | When to use | Command |
|------|-------------|---------|
| `query` | Find code by concept | `gitnexus_query({query: "auth validation"})` |
| `context` | 360-degree view of one symbol | `gitnexus_context({name: "validateUser"})` |
| `impact` | Blast radius before editing | `gitnexus_impact({target: "X", direction: "upstream"})` |
| `detect_changes` | Pre-commit scope check | `gitnexus_detect_changes({scope: "staged"})` |
| `rename` | Safe multi-file rename | `gitnexus_rename({symbol_name: "old", new_name: "new", dry_run: true})` |
| `cypher` | Custom graph queries | `gitnexus_cypher({query: "MATCH ..."})` |

## Impact Risk Levels

| Depth | Meaning | Action |
|-------|---------|--------|
| d=1 | WILL BREAK — direct callers/importers | MUST update these |
| d=2 | LIKELY AFFECTED — indirect deps | Should test |
| d=3 | MAY NEED TESTING — transitive | Test if critical path |

## Resources

| Resource | Use for |
|----------|---------|
| `gitnexus://repo/motives-erp/context` | Codebase overview, check index freshness |
| `gitnexus://repo/motives-erp/clusters` | All functional areas |
| `gitnexus://repo/motives-erp/processes` | All execution flows |
| `gitnexus://repo/motives-erp/process/{name}` | Step-by-step execution trace |

## Self-Check Before Finishing

Before completing any code modification task, verify:
1. `gitnexus_impact` was run for all modified symbols
2. No HIGH/CRITICAL risk warnings were ignored
3. `gitnexus_detect_changes()` confirms changes match expected scope
4. All d=1 (WILL BREAK) dependents were updated

## Keeping the Index Fresh

After committing code changes, the GitNexus index becomes stale. Re-run analyze to update it:

```bash
npx gitnexus analyze
```

If the index previously included embeddings, preserve them by adding `--embeddings`:

```bash
npx gitnexus analyze --embeddings
```

To check whether embeddings exist, inspect `.gitnexus/meta.json` — the `stats.embeddings` field shows the count (0 means no embeddings). **Running analyze without `--embeddings` will delete any previously generated embeddings.**

> Claude Code users: A PostToolUse hook handles this automatically after `git commit` and `git merge`.

## CLI

| Task | Read this skill file |
|------|---------------------|
| Understand architecture / "How does X work?" | `.claude/skills/gitnexus/gitnexus-exploring/SKILL.md` |
| Blast radius / "What breaks if I change X?" | `.claude/skills/gitnexus/gitnexus-impact-analysis/SKILL.md` |
| Trace bugs / "Why is X failing?" | `.claude/skills/gitnexus/gitnexus-debugging/SKILL.md` |
| Rename / extract / split / refactor | `.claude/skills/gitnexus/gitnexus-refactoring/SKILL.md` |
| Tools, resources, schema reference | `.claude/skills/gitnexus/gitnexus-guide/SKILL.md` |
| Index, status, clean, wiki CLI commands | `.claude/skills/gitnexus/gitnexus-cli/SKILL.md` |

<!-- gitnexus:end -->
