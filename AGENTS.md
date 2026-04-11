# ERP

## 项目介绍

服装外贸公司 ERP 系统。技术参考：《软件设计的哲学》《代码整洁之道》《架构整洁之道》

## 项目结构

### 技术栈

| 层 | 技术 |
|---|------|
| 前端 | Vue 3 + Element Plus + Vite |
| 后端 | Spring Boot + JPA |

### 目录结构

**前端**：

```
motives-erp-ui/src/
├── application/                     # 应用层（业务代码）
│   ├── view/                        # 页面视图
│   │   ├── manager/                 # 列表入口：XxxMgr.vue
│   │   ├── domain/                  # 详情与子组件：XxxEdit.vue + 子面板
│   │   ├── common/                  # 通用组件：HeroHeader、HeroStat、RichCellEditor
│   │   └── support/                 # 可复用组件：选择器、链接、单元格
│   ├── api/                         # API 封装：按资源分文件
│   ├── model/                       # DTO/Query/VO/Enums：一个聚合根一个文件
│   ├── dictionary/                  # 字典定义：SysDictionary、BizDictionary
│   ├── service/                     # 前端业务规则：XxxService.canEdit/canSubmit
│   └── common/                      # 共享常量：const.ts、permissions.ts
│
└── framework/                       # 框架层（基础设施）
    ├── component/                   # 通用组件（16个）
    ├── util/                        # Hooks（11个）+ 工具类
    ├── layout/                      # 布局组件（2个）
    └── theme/                       # 主题样式
```

**后端**：

```
motives-erp-service/src/main/java/com/motiveschina/erp/
├── domain/                          # 领域层
│   ├── bulk/                        # 大货模块
│   ├── material/                    # 物料模块
│   ├── production/                  # 生产模块
│   └── sys/                         # 系统模块
│
├── application/                     # 应用层
│   ├── controller/                  # Controller（REST 入口）
│   ├── service/                     # Service（用例入口）
│   │   └── manager/                 # Manager（跨模块协调）
│   ├── model/                       # Model（DTO/VO/Query/Command）
│   ├── converter/                   # Converter（实体↔DTO转换）
│   └── actions/                     # Action（操作权限定义）
│
└── framework/                       # 框架层（基础设施）
    ├── core/                        # 核心基类
    ├── utils/                       # 工具类
    └── core/action/                 # Action 基础设施
```

### 编译命令

```shell
# 后端
./mvnw clean compile                  # Compile only

# 前端
pnpm run dev                          # Start dev server (Vite)
pnpm run build                        # Build for production
```

---

## 核心开发要求

- **先 Skill 再写**：做任何事之前先看可用 Skill 或对应文档
- **禁止魔法值**：使用 const、枚举、SysDictionary
- **精简注释**：必要注释，业务含义
- **语义化命名**：业务字段语义化，避免技术术语
- **回答简练**：符号、表格、代码片段

---

## 前端开发

### 开发场景索引

| 场景 | 特征/触发条件 | 文档 |
|------|--------------|------|
| 首次开发 | 不熟悉框架工具 | `doc/frontend/framework-tools.md`（必读） |
| 创建列表页（简单） | 单文件、弹窗编辑、无复杂子表 | `doc/frontend/crud-simple-mode.md` |
| 创建详情页（高级） | Mgr+Edit 双文件、有明细子表 | `doc/frontend/crud-advanced-mode-mgr.md` + `doc/frontend/crud-advanced-mode-edit.md` |
| 批量编辑子表 | 行编辑模式、表格行批量操作 | `doc/frontend/row-editing-mode.md` |
| 开发子组件 | Props 设计、数据同步 | `doc/frontend/sub-component-development.md` |
| 定义 DTO/Query | $action 字段、前后端契约 | `doc/frontend/dto.md` |
| 封装 API | REST API 调用封装 | `doc/frontend/api.md` |
| 表格列格式化 | 状态列、金额列、日期列 | `doc/frontend/table-column-formatting.md` + `doc/frontend/dictionary.md` |
| 使用选择器 | 数据选择器组件 | `doc/frontend/selector.md` + `doc/frontend/rich-cell-editing.md` |

### 常见问题速查

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| **表格状态列** | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` | 手写 `row.status === 'DRAFT' ? '草稿' : '已生效'` |
| **表格金额列** | `:formatter="appGridFormatter.money()"` | 无格式化或手写格式化 |
| **状态判断** | `XxxService.canEdit(row)` 或 `row.$action?.edit` | 魔法字符串 `row.status === 'DRAFT'` |
| **子组件刷新** | `watch(() => props.order.version, ...)` | 子组件 watch props deep |
| **Props 设计** | 传递聚合根 DTO `:order="order"` | 传递多个基础类型 `:id :name :code` |
| **列表空值** | 空就空着，不加占位符 | `\|\| '-'` 或 `?? '-'` |

---

## 后端开发

### 开发场景索引

| 场景 | 特征/触发条件 | 文档 |
|------|--------------|------|
| 创建实体 | 新增数据表、领域对象 | `doc/backend/entity-design.md` |
| 实现业务用例 | Service 层、事务控制、权限校验 | `doc/backend/service.md` |
| 提供 REST API | Controller 层、HTTP 入口 | `doc/backend/controller.md` |
| 定义 Model | DTO/VO/Query/Command、$action 序列化 | `doc/backend/model.md` |
| 实体与 DTO 转换 | Converter 层、挂 $action、补平外键 | `doc/backend/converter.md` |
| 跨模块协调 | Manager 层、涉及 ≥2 模块 | `doc/backend/manager.md` |
| 实现查询接口 | 列表查询、Repository 方法 | `doc/backend/query.md` |

### 分层依赖规则

| 调用方 | 允许调用 | 禁止调用 |
|--------|---------|---------|
| **Controller** | Service | Repository、Manager、Converter、Domain、其他 Controller |
| **Service** | Repository、Manager、Converter、Domain | Controller、其他 Service、**EntityManager** |
| **Manager** | Repository、Domain | Service、EntityManager |
| **Converter** | Domain、Model | Repository、Service、Manager |
| **Domain（实体）** | 无 | 所有应用层类 |

### 常见技术方案

| 方案 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| **事务控制** | Service 加 `@Transactional`，Manager 不加 | Manager 加事务 |
| **事件回放** | `SUM(出入库记录)` 计算当前库存 | 内存累加 `a = a - b` |
| **金额计算** | `NumberUtil.add(a, b)` | 手写 null 检查 + add |
| **数据汇总** | 数据库 `SUM()` 查询 | 内存循环累加 |
| **批量保存** | `repository.saveAll(entities)` | 循环 `save()` |
| **业务检查** | `AssertionUtils.must(condition, "错误信息")` | 手写 if-throw |
| **加载实体** | `repository.require(id, '错误信息')` | `getById(id)` + 手动判空 |
| **业务异常** | `BusinessException.of("错误信息")` | 其他异常类型 |
| **判断 ID 相同** | `entity.hasTheSameId(other)` | `Objects.equals(entity.getId(), other.getId())` |
| **子实体管理** | 主实体提供 `addItem/removeItem/findItem` | 子实体自己管理集合 |
| **生命周期方法** | `tidy()` 只做汇总计算 | `tidy()` 调用 Repository 或业务方法 |

---

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **motives-erp** (15223 symbols, 41300 relationships, 300 execution flows). Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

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