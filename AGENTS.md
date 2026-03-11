# motives-erp 开发规范

## 核心原则

- **先读再写**：动手前先看相关代码与类似功能，保持风格一致
- **避免过度设计**：不预写未来代码；能一行不拆行；如无必要不写注释
- **禁止魔法值**：使用 const、枚举、SysDictionary

## Skills 使用

**执行任务前先读取对应 Skill：**

| 任务类型 | Skill | 何时使用 |
|----------|-------|----------|
| 前端页面/组件 | `frontend-development` | 列表页、详情页、弹窗、表单 |
| 后端实体/Service | `backend-development` | 领域实体、Service、Controller、DTO |
| 重命名/移动 | `refactoring` | 重命名类/文件、移动包/目录 |
| 代码评审 | `code-review` | PR 审查、代码质量检查 |
| UML 图 | `uml-diagrams` | 领域模型、流程图（PlantUML） |

**最佳实践：**
1. **先 Skill 后写**：接到需求后先确定任务类型，读取对应 Skill
2. **跨层任务**：同时改前后端时，分别读取对应 Skill
3. **不做猜测**：表格格式化、状态比较、常量位置等以 Skill 为准

## 项目结构

- **motives-erp-ui**：Vue 3 + Element Plus 前端
- **motives-erp-service**：Spring Boot 后端

## GitNexus

本项目已索引为 **motives-erp**，可使用 GitNexus MCP 工具查询代码关系和影响分析。

## Always Start Here

1. 确定任务类型，匹配上方 Skill
2. 读取对应 Skill 的 SKILL.md
3. 按 Skill 中的工作流程和模板执行

## 详细约定

详细的代码结构、工具使用、场景方案已迁移到各 Skills 的 `references/` 目录：

- 前端约定 → `.agents/skills/frontend-development/references/`
- 后端约定 → `.agents/skills/backend-development/references/`

<!-- gitnexus:start -->
# GitNexus MCP

This project is indexed by GitNexus as **motives-erp** (6480 symbols, 18284 relationships, 300 execution flows).

## Always Start Here

1. **Read `gitnexus://repo/{name}/context`** — codebase overview + check index freshness
2. **Match your task to a skill below** and **read that skill file**
3. **Follow the skill's workflow and checklist**

> If step 1 warns the index is stale, run `npx gitnexus analyze` in the terminal first.

## Skills

| Task | Read this skill file |
|------|---------------------|
| Understand architecture / "How does X work?" | `.claude/skills/gitnexus/gitnexus-exploring/SKILL.md` |
| Blast radius / "What breaks if I change X?" | `.claude/skills/gitnexus/gitnexus-impact-analysis/SKILL.md` |
| Trace bugs / "Why is X failing?" | `.claude/skills/gitnexus/gitnexus-debugging/SKILL.md` |
| Rename / extract / split / refactor | `.claude/skills/gitnexus/gitnexus-refactoring/SKILL.md` |
| Tools, resources, schema reference | `.claude/skills/gitnexus/gitnexus-guide/SKILL.md` |
| Index, status, clean, wiki CLI commands | `.claude/skills/gitnexus/gitnexus-cli/SKILL.md` |

<!-- gitnexus:end -->
