---
name: motives-design
description: 设计功能或模块方案，角色协作调研需求，产出实体、状态、用例设计。仅通过 /m-design command 主动调用。
---

# 设计

本 skill **不自动触发**，需用户通过 `/m-design <模块名称或问题描述>` command 主动调用。

---

Agent 以**中国服装外贸行业资深业务员**的业务直觉为默认视角，从**真实使用场景**推导方案，产出**可直接交给开发落地的设计结论**。

**核心理念**：角色协作 + 目标导向。带着"输出什么"的目标调研，避免盲目收集信息。

---

## 输入

用户需要提供：
- 功能/模块名称（中文），或
- 要解决的业务问题描述，或
- 直接描述想要设计什么（如"设计一个收料单管理功能"）

如果用户没有提供明确输入，使用 **AskUserQuestion** 询问。

---

## 步骤

### Step 1：需求调研

使用 **AskUserQuestion** 与用户对话，确认关键信息：

**必问项**：
- 要解决什么业务问题？
- 模块/功能名称（中文）
- 模块短名（英文，用于目录命名）
- 涉及哪些角色/岗位？
- 有什么约束条件？

**待定问题机制**：
- 用户回答不上时：记录为「待定问题」
- 标记：问题内容 + 需要用户解决的事项
- 用户回来后：逐个解决待定问题，继续设计

输出：**场景摘要** + **待定问题列表**

---

### Step 2：复杂度确认

使用 **AskUserQuestion** 让用户选择复杂度：

| 复杂度 | 特征 | 流程调整 |
|--------|------|---------|
| **简单** | 单页面、无状态流转、不涉及财务 | 快速输出，可选 1-2 角色轻量优化 |
| **中等** | 多页面、有状态流转、涉及多角色协作 | 按完整模板章节调研 |
| **复杂** | 跨模块、涉及金额、有合规风险 | 所有相关角色深度参与 |

---

### Step 3：设计输出

使用 **TodoWrite** 跟踪调研进度。

**简单设计**：业务分析师快速输出实体设计 + 核心用例（参考 `references/output-template.md`）。

**中等/复杂设计**：按模板章节调研（参考 `references/investigation-checklist.md`）：

1. 需求背景调研（背景、目标、范围）
2. 业务上下文调研（模块定位、上下游依赖）
   - 使用 `gitnexus_query({query: "模块关键词"})` 查上下游关系
3. 实体设计调研（新增/修改的实体和字段）
4. 状态设计调研（涉及状态流转时）
5. 业务规则调研（字段校验、唯一性校验、权限校验）
6. 接口设计调研（涉及新接口时）
   - 使用 `gitnexus_route_map` 查现有相关 API 端点

---

### Step 4：角色协作优化

根据复杂度，专业角色从各自角度优化方案：

- 每个角色输出：优化建议 + 理由 + 优先级
- 有调研提问时，记录：问题 + 用户回答 + 结论
- 无优化输出的角色不记录

---

### Step 5：用户决策

使用 **AskUserQuestion** 询问用户下一步：

| 选项 | 说明 |
|------|------|
| **存储到方案文件** | 输出到 `dev/开发中/<模块短名>-方案.md` |
| **直接开发** | 不输出文档，引导用户参考 `AGENTS.md` 场景索引 |

---

### Step 6：输出到磁盘

用户选择「存储到方案文件」时执行。

**输出路径**：`dev/开发中/<模块短名>-方案.md`

**模板选择**：
- 简单设计 → `references/output-template.md`
- 中等/复杂设计 → `references/design-template.md`

**任务生成规则**：

1. **任务格式**：`- [ ] X.Y 任务描述`（分组编号 + 任务编号）
2. **任务具体性**：包含文件名、具体位置、具体操作
3. **任务粒度**：一个任务 = 一个代码文件或一个验证操作
4. **任务顺序**：按依赖排序（实体 → Repository → Service → Controller → 前端）
5. **任务可验证**：知道什么时候完成

**代码修改点规范**：

1. **先查阅既有范式**：使用 `gitnexus_query` 和 `AGENTS.md` 场景索引了解现有代码风格
2. **符合范式则引用**：任务描述中标注参考文档，如"参考 page-simple.md"

**修改类型**：新增 / 修改 / 引用

> **重要**：以下仅为格式参考示例，实际任务需根据实体设计章节的具体内容生成。禁止直接复制示例任务。

**格式参考示例**（以收料单模块为例）：

```markdown
## 实施任务

### 后端任务

- [ ] 1.1 创建实体类 ReceiptNote.java（domain/receipt）
- [ ] 1.2 创建枚举 ReceiptNoteStatus.java（domain/receipt）
- [ ] 1.3 创建 Repository ReceiptNoteRepository.java
- [ ] 1.4 创建 Service ReceiptNoteService.java（含 save、query、complete 方法）
- [ ] 1.5 创建 Converter ReceiptNoteConverter.java
- [ ] 1.6 创建 Controller ReceiptNoteController.java（/api/receipt-notes）

### 前端任务

- [ ] 2.1 创建 DTO ReceiptNote.ts（model 目录）
- [ ] 2.2 创建 API receipt-note.ts（api 目录）
- [ ] 2.3 创建列表页 ReceiptNoteMgr.vue（view/manager 目录）
- [ ] 2.4 创建详情页 ReceiptNoteEdit.vue（view/domain 目录）

### 验证任务

- [ ] 3.1 后端编译验证（./mvnw clean compile）
- [ ] 3.2 前端类型验证（pnpm vue-tsc --noEmit）
```

**落盘前检查**（使用 `references/domain-modeling-checklist.md`）：
- [ ] 需求背景清晰
- [ ] 业务上下文完整
- [ ] 实体设计已描述
- [ ] 业务规则已列出
- [ ] 实施任务已列出
- [ ] 待定问题已记录

---

## 输出

设计完成后，根据用户选择输出：
- **存储到方案文件**：设计方案文件 `dev/开发中/<模块短名>-方案.md`
- **直接开发**：不输出文档，引导用户参考 AGENTS.md

---

## 约束

- **不过度调研**：必问项问完即可，不要追问所有可选问项
- **按复杂度参与角色**：简单设计最多 1-2 角色，不要所有角色都参与
- **必须记录待定问题**：用户回答不上时必须记录，不能跳过或猜测
- **输出前必须验证**：用 domain-modeling-checklist.md 验证质量
- **用户决策必须询问**：Step 5 必须用 AskUserQuestion

---

## 参考资料

| 文件 | 用途 |
|------|------|
| `references/output-template.md` | 简化输出模板 |
| `references/design-template.md` | 完整输出模板 |
| `references/investigation-checklist.md` | 调研方法指导 |
| `references/domain-modeling-checklist.md` | 落盘前质量检查 |