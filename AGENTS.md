# motives-erp 开发规范

## 原则

- **先读再写**：动手前先看相关代码与类似功能，保持风格一致；不做多余输出。
- **极简领域**：领域只做聚合内整理（tidy）、查找/移除子项（find/remove）、内部计算；不做用例、不做状态机、不预写 canXxx/submit/complete。增删改查与状态变更在应用层完成。
- **应用层驱动用例**：Controller 只调 Service；Service 是用例入口，直接编排实体与 Manager，并用 Converter 完成实体 ↔ DTO 转换；跨聚合逻辑放在 Manager，入参领域对象，Manager 间不互调。
- **后端调用与依赖（严格遵守）**：Controller 仅可调用 Service；Service 仅可调用 Repository、Manager、infra、Converter。同层禁止互相依赖（如 Service↔Service、Manager↔Manager、Converter↔Converter），只允许单向、向稳定方向依赖；依赖倒置（如 infra 实现 domain 接口）除外。细节见「后端开发」SKILL 中「调用与依赖」。
- **listXxx 等列表类接口**：Service 返回 DTO/VO，在 Service 内用 Converter 完成转换；Controller 直接透传 Service 返回值。
- **避免过度设计**：不预写未来可能用到的代码；能一行不拆行；如无必要不写注释；Service 不因"行多"拆方法，除非复用。

## 代码风格

- 如无必要不写注释；能写一行不拆行，尽量用 optional 处理而不是三元运算符。
- 不预写未来可能用到的代码；遵循避免过度设计原则。

---

## Skills 使用（必读）

**具体实现细节、约定、示例均在 `.agents/skills` 下。执行任务前应先判断任务类型，读取对应 SKILL 并按其中约定执行。**

| 任务类型 | 使用的 Skill | 何时读取 |
|----------|--------------|----------|
| 前端：列表/详情/弹窗/表单/表格/状态判断/常量与枚举 | **前端开发** | 做任何前端页面或组件前 |
| 后端：领域实体/Service/Controller/DTO/Converter/事务/校验 | **后端开发** | 做任何后端接口、实体或业务逻辑前 |
| 画领域模型图、流程图、时序图 | **绘制 UML** | 需要产出 .puml 或说明模型/流程时 |
| 重命名类/文件/组件、移动包或目录 | **重构** | 做重命名或移动前 |
| 代码评审、PR 审查 | **代码评审** | 用户请求 code review 时 |
| 从 motives-erp 抽取开发框架、生成空白脚手架 | **framework-skeleton** | 用户要将应用抽象为可复用框架或创建新项目骨架时 |

**最佳实践：**

1. **先 Skill 后写**：接到需求后先确定任务类型，打开对应 SKILL 扫一遍通用约定与示例，再动手。
2. **跨层任务**：同时改前端与后端时，分别读「前端开发」与「后端开发」；涉及模型或流程说明时再读「绘制 UML」。
3. **不做猜测**：表格列怎么格式化、状态怎么比较、常量放哪里、save 流程怎么写等，以 SKILL 为准。

---

## 项目结构

- **motives-erp-ui**：前端项目，基于 Vue 3 + Element Plus。
- **motives-erp-service**：后端项目，基于 Spring Boot。
- **scripts**：项目脚本，如数据库迁移、数据初始化等。

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **motives-erp** (6213 symbols, 17592 relationships, 300 execution flows). Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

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

## CLI

- Re-index: `npx gitnexus analyze`
- Check freshness: `npx gitnexus status`
- Generate docs: `npx gitnexus wiki`

<!-- gitnexus:end -->
