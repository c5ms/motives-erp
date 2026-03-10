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
# GitNexus MCP

This project is indexed by GitNexus as **motives-erp** (6448 symbols, 18232 relationships, 300 execution flows).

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
