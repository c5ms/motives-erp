# ERP

## 概述及原则
- **项目定位**：服装外贸公司ERP系统。
- **技术参考**：《软件设计的哲学》《代码整洁之道》《架构整洁之道》》
- **回答简练**：回答用户的时候优先使用符号，表格，代码片段回答，而不是大段文字，足够简单的话可以考虑像个原始人一样只用关键词+符号回答
- **先 Skill 再写**：做任何事之前先看看有哪些 Skill 可用，然后再执行
- **禁止魔法值**：使用 const、枚举、SysDictionary
- **精简注释**：添加必要的注释，避免重复或复杂的注释，对业务字段要描述其业务含义
- **语义化**：对业务字段进行语义化命名，避免使用技术术语

## 项目结构

- **motives-erp-ui**：Vue 3 + Element Plus 前端
- **motives-erp-service**：Spring Boot 后端

## 编译命令

### 后台 (motives-erp-service)

```shell
# Build
./mvnw clean compile                  # Compile only
```

### 前端 (motives-erp-ui)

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
| 开发后端代码 | `dev-backend` |
| 开发前端代码 | `dev-frontend` |
| 设计实现方案 | `design-feature` |
| 设计复杂功能 | `design-module` |
| 评审代码质量 | `review` |


## 代码约定

详细的代码结构、工具使用、场景方案已迁移到各 Skills 的 `references/` 目录：

- 前端约定 → `.agents/skills/dev-frontend/references/`
- 后端约定 → `.agents/skills/dev-backend/references/`


<!-- gitnexus:start -->
# GitNexus MCP

This project is indexed by GitNexus as **motives-erp** (7403 symbols, 20964 relationships, 300 execution flows).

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
