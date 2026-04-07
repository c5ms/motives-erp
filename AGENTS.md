# motives-erp 开发规范


## 项目结构

- **motives-erp-ui**：Vue 3 + Element Plus 前端
- **motives-erp-service**：Spring Boot 后端


## 核心原则

- **先读再写**：动手前先看相关代码与类似功能，保持风格一致
- **先 Skill 再写**：写代码前必须先看对应 Skill，禁止凭惯性开发新范式
- **跨层任务**：同时改前后端时，分别读取对应 Skill
- **不做猜测**：表格格式化、状态比较、常量位置等以 Skill 为准
- **避免过度设计**：不预写未来代码；能一行不拆行；如无必要不写注释
- **禁止魔法值**：使用 const、枚举、SysDictionary
- **精简注释**：添加必要的注释，避免重复或复杂的注释，对业务字段要描述其业务含义
- **业务语义化**：对业务字段进行语义化命名，避免使用技术术语

## 编译命令

### Backend (motives-erp-service)

```shell
# Build
./mvnw clean compile                  # Compile only
```

### Frontend (motives-erp-ui)

```shell
# Development
pnpm run dev                        # Start dev server (Vite)

# Build
pnpm run build                      # Build for production
```

## Skills 使用


**执行任务前先读取对应 Skill：**

| 你要做的事 | 读这个 Skill |
|-----------|-------------|
| 开发后端代码（实体、Service、Controller） | `dev-backend` |
| 开发前端页面（列表、详情、弹窗） | `dev-frontend` |
| 设计单功能优化方案 | `design-feature` |
| 设计新模块完整方案 | `design-module` |
| 评审代码质量 | `review` |


## 代码约定

详细的代码结构、工具使用、场景方案已迁移到各 Skills 的 `references/` 目录：

- 前端约定 → `.agents/skills/dev-frontend/references/`
- 后端约定 → `.agents/skills/dev-backend/references/`


<!-- gitnexus:start -->
# GitNexus MCP

This project is indexed by GitNexus as **motives-erp** (7405 symbols, 21080 relationships, 300 execution flows).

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
