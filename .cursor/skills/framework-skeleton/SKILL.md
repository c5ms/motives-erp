---
name: framework-skeleton
description: 从 motives-erp 提取通用代码生成空白开发框架，复制 framework 层与配置、编译验证、Spring Boot 启动、前端编译、创建简单/复杂/下游业务三类 demo。Use when user asks to create a new development framework from motives-erp, scaffold a blank project (用 framework-skeleton 创建/创建新的空白项目), or extract generic code into a reusable skeleton.
---

# 从 motives-erp 抽取开发框架

将 motives-erp 抽象为可复用的开发框架，输出到用户指定目录。执行前先读 [reference.md](reference.md) 的「通用 vs 业务划分」「文件清单」；demo 设计见 [demo-scenarios.md](demo-scenarios.md)。

---

## 指令解析

从用户自然语言中解析以下字段，用于后续步骤：

| 字段 | 解析规则 | 示例 |
|------|----------|------|
| **项目名** | 「叫做 X」「名为 X」「项目名 X」「创建 X」中的 X；若无则询问 | motives-ai |
| **目标目录** | 「放到 X」「输出到 X」「在 X 下」「X 目录」中的 X；若无则用当前项目父目录 | /Users/wangzc/codes_motives |
| **目标业务** | 「用来实现 X」「做 X」「X 平台/系统」中的 X；用于 demo 场景选取 | AI辅助工具平台 |

**输出根路径**：`{目标目录}/{项目名}`，如 `/Users/wangzc/codes_motives/motives-ai`。子目录为 `{项目名}-service`、`{项目名}-ui`。

**典型指令示例**：「用 framework-skeleton 创建一个新的空白项目，叫做 motives-ai，用来实现公司的 AI 辅助工具的平台开发。放到 /Users/wangzc/codes_motives」→ 项目名 motives-ai，目标目录 /Users/wangzc/codes_motives，目标业务 AI辅助工具平台，输出根路径 /Users/wangzc/codes_motives/motives-ai。

---

## 工作流

```
[ ] 1. 分析通用 vs 业务
[ ] 2. 复制通用文件
[ ] 3. 后端编译通过
[ ] 4. Spring Boot 启动
[ ] 5. 前端编译通过
[ ] 6. 创建简单 demo
[ ] 7. 创建复杂 demo
[ ] 8. 创建下游业务 demo
```

---

## Step 1：分析通用 vs 业务

按 reference.md 的「通用 vs 业务划分」执行：

- **后端**：`framework.*`、根配置、ErpApplication、数据库迁移/初始化脚本为通用；`domain.*`、`application.controller.*`、`application.service.*`、`application.converter.*`、`application.model.*` 中与业务领域强绑定的为业务。
- **前端**：`framework.*`、入口/路由/布局为通用；`application.view.*`、`application.api.*`、`application.model.*`（dto/query/vo/enums）、`application.service.*` 中与业务强绑定的为业务。
- **Skills**：前端开发、后端开发、UML、重构、代码评审 为通用；examples 中引用 Customer、BulkOrder 等视为示例，可保留或替换为 demo 业务名。

详细清单见 reference.md。

---

## Step 2：复制通用文件

设输出根路径为 `{root}` = `{目标目录}/{项目名}`（如 `/Users/wangzc/codes_motives/motives-ai`）。

1. 创建目录结构：`{root}/{项目名}-service`、`{root}/{项目名}-ui`、`{root}/.cursor/skills`。
2. 复制后端到 `{root}/{项目名}-service`：`framework` 包、`config`、`ErpApplication`、`pom.xml`、`application*.yml`、`scripts`。
3. 复制前端到 `{root}/{项目名}-ui`：`framework` 目录、`main.ts`、`App.vue`、`router`、`vite.config.*`、`package.json`、`index.html`、`tailwind/theme`。
4. 复制 Skills 到 `{root}/.cursor/skills`：前端开发、后端开发、UML、重构、代码评审；AGENTS.md。
5. 包名/应用名：将 `com.motiveschina.erp` → `com.motiveschina.{项目名}`（如 `com.motiveschina.motivesai`），`motives-erp` → `{项目名}`；ErpApplication 改名为 `{项目名}Application`（如 MotivesAiApplication）。详见 reference.md。

---

## Step 3：后端编译通过

- 执行 `mvn clean compile -f {项目名}-service`（在 `{root}` 下）。
- 若缺少依赖：检查 pom.xml 中业务模块的依赖，移除业务特有依赖或补充占位实现。
- 若 domain/application 被引用：保留最小领域（如 sys 下的 BizDict、Serial 等基础能力），或创建空壳模块满足编译。

---

## Step 4：Spring Boot 启动

- 执行 `mvn spring-boot:run -f {项目名}-service`（在 `{root}` 下）。
- 确保数据源、端口配置正确；可先用 H2 内存库或简化配置。
- 若启动失败：根据报错移除/替换业务 Bean（如 Ding 审批、业务 Service）。

---

## Step 5：前端编译通过

- 执行 `cd {项目名}-ui && npm install && npm run build`（在 `{root}` 下）。
- 若路由/菜单引用业务页面：改为空路由或 demo 占位页。
- 若 api/model 引用业务：删除或替换为 demo 占位。

---

## Step 6：创建简单 demo

- 选一个单表、单聚合根的领域，按「简单模式」实现：实体 + Repository + Service + Controller + Converter + DTO/Query。
- 前端：XxxMgr.vue（列表 + AppEditorWindow 弹窗）、api、model、XxxService。
- 参考：后端/前端 SKILL 的「简单模式」示例；demo 场景见 demo-scenarios.md。

---

## Step 7：创建复杂 demo

- 选一个主从聚合的领域，按「高级模式」实现：主实体 + 子项、tidy/addItems/removeItem、Manager 编排。
- 前端：Mgr + domain/XxxEdit、hero-page、子面板、@saved/@deleted。
- 参考：后端/前端 SKILL 的「高级模式」示例；demo 场景见 demo-scenarios.md。

---

## Step 8：创建下游业务 demo

- 选一个依赖上游数据的场景：如「B 依赖 A 的结果做创建」。
- 实现：listAvailable、addItemsFromXxx、跨聚合 Manager 调用。
- 前端：跨页快捷操作（putQuickActions/onQuickAction）、从 A 页跳转到 B 页并带参创建。

---

## Demo 场景选取

根据用户对「系统目标业务」的描述，在 demo-scenarios.md 中选取或构造一个小业务场景：

- 简单 demo：单实体 CRUD（如字典、标签、分类）。
- 复杂 demo：主从单据（如订单+明细、计划+行项）。
- 下游 demo：上下游关联（如计划→订单、申请→审批）。

优先选与用户业务语义接近的场景，便于理解框架用法。

---

## 补充步骤（按需）

- **数据库**：提供 Flyway/Liquibase 迁移脚本或初始化 SQL，确保 demo 表结构可创建。
- **认证**：若框架含安全模块，提供简化认证或 mock，便于本地运行。
- **README**：在目标目录生成 README，说明如何编译、启动、以及 demo 入口。
