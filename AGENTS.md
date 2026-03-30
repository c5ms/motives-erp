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
| 前端页面/组件 | `frontend-development` | 列表页、详情页、弹窗、表单 |
| 后端实体/Service | `backend-development` | 领域实体、Service、Controller、DTO |
| 重命名/移动 | `refactoring` | 重命名类/文件、移动包/目录 |
| 代码评审 | `code-review` | PR 审查、代码质量检查 |
| UML 图 | `uml-diagrams` | 领域模型、流程图（PlantUML） |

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

## GitNexus

本项目已索引为 **motives-erp**，可使用 GitNexus MCP 工具查询代码关系和影响分析。

## Always Start Here

1. **检索 Memory**（若可用）：`memory_search_nodes({query: "motives-erp"})`
2. 确定任务类型，匹配上方 Skill
3. 读取对应 Skill 的 SKILL.md
4. 按 Skill 中的工作流程和模板执行
5. **更新 Memory**（若可用且有重要信息）：记录决策、方案、里程碑

## 详细约定

详细的代码结构、工具使用、场景方案已迁移到各 Skills 的 `references/` 目录：

- 前端约定 → `.agents/skills/frontend-development/references/`
- 后端约定 → `.agents/skills/backend-development/references/`

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **motives-erp** (13827 symbols, 38188 relationships, 300 execution flows). Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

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
