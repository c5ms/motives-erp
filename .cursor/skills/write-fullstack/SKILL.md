---
name: write-fullstack
description: 开发独立完整的前后台功能时，协调并引用 write-controller、write-service-manager、write-manager-page、write-domain-component 四个技能，保证前后端风格一致、分层清晰。在用户要求开发完整功能、前后台一起做、或新增一个管理模块时使用。
---

# 独立完整前后台开发（Subagent）

开发**一个独立完整的前后台管理功能**时，本技能作为协调入口，按环节引用以下四个技能，保证后端 API、应用层、前端列表/详情/domain 组件风格一致、分层清晰。

## 何时使用本技能

- 用户要求「开发完整前后台」「前后台一起做」「新增一个管理模块」时
- 用户要求「从接口到页面全做」「做一个完整的 Xxx 管理」时
- 需要同时涉及 Controller、Service/Manager、Manager 页、Domain 组件时

## 引用的技能（必须按环节阅读并遵循）

| 环节 | 技能路径 | 用途 |
|------|----------|------|
| 后端 API | `.cursor/skills/write-controller/SKILL.md` | Controller 设计、路径、HTTP 方法、OpenAPI、Converter |
| 后端应用层 | `.cursor/skills/write-service-manager/SKILL.md` | Service 与 Manager 职责、事务、Repository、领域调用 |
| 前端列表+管理入口 | `.cursor/skills/write-manager-page/SKILL.md` | 简单/复杂模式、列表+编辑、openById、表格与表单约定 |
| 前端详情/子面板/选择器 | `.cursor/skills/write-domain-component/SKILL.md` | 详情页、子面板、弹窗选择器、与 Manager 的衔接 |

**实现时**：做到某一层（如 Controller、Service、Manager 页、Domain 组件）时，**先读取对应技能的 SKILL.md**，再按该技能规则实现，不要跳过。

## 推荐开发顺序与技能对应

1. **确定业务与模式**
   - 单表/主从简单 → 简单模式（列表 + 同页编辑）
   - 主从复杂、多面板/多子模块 → 复杂模式（列表 + 独立详情页）
   - 参考：**write-manager-page** 中的「两种模式概览」「如何选择模式」

2. **后端：领域与持久层（若尚未有）**
   - 需要新建实体/聚合时，使用 **write-domain** 技能（`.cursor/skills/write-domain/SKILL.md`）。
   - 本技能主要协调「应用层 + 接口 + 前端」，领域建模按 write-domain 执行。

3. **后端：应用层**
   - 先读 **write-service-manager**：实现 `XxxService`（query/save/delete/getById 等）、必要时 `XxxManager`。
   - 再读 **write-controller**：实现 `XxxController`，路径、参数、返回类型与 Service/Converter 对齐。

4. **前端：API + 模型**
   - 在 `motives-erp-ui` 中补齐 `xxxApi.ts`、`XxxDto`、`XxxQuery`、枚举/字典等，与后端接口一致。

5. **前端：Manager 页**
   - 读 **write-manager-page**：实现 `XxxMgr.vue`（列表、查询、新建、行操作）。
   - 简单模式：同页 `AppEditorWindow` + `useDataEditor`。
   - 复杂模式：`useOpenById()`，列表 `v-show="!id"`，详情 `v-if="id"` 渲染 domain 下的 `XxxEdit.vue`。

6. **前端：Domain 组件（仅复杂模式）**
   - 读 **write-domain-component**：实现 `view/domain/<domain>/XxxEdit.vue`（useDataDetail、多面板、子组件）。
   - 若有子面板、选择器、导入弹窗，按 write-domain-component 中的「子面板」「弹窗/选择器」约定实现，并保证 `@saved`/`@deleted`/`@confirm` 与 Manager 或详情页的刷新逻辑衔接。

## 检查清单（前后台打通后）

- [ ] 后端：Controller 路径与方法符合 write-controller；Service/Manager 符合 write-service-manager
- [ ] 前端：Manager 页符合 write-manager-page（表格列、formatter、错误处理、菜单注册）
- [ ] 复杂模式：详情页与 domain 组件符合 write-domain-component；删除后 `emit('deleted')`，Manager 执行 `backToList()`
- [ ] API、Dto、Query、枚举前后端命名与语义一致

按上述顺序与技能引用开发，即可保证「独立完整前后台」功能在风格与分层上一致、可维护。
