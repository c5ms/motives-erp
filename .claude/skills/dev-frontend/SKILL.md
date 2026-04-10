---

## name: dev-frontend
description: 开发前端 Vue 3 页面，产出列表页、详情页、弹窗、表单。触发：创建或修改前端业务逻辑。

# 前端开发

## 核心原则

- **先读再写**：动手前先看相关代码与类似功能，保持风格一致
- **先 Skill 再写**：写代码前必须先看对应 Skill，禁止凭惯性开发新范式
- **避免过度设计**：不预写未来代码；能一行不拆行；如无必要不写注释
- **禁止魔法值**：使用 const、枚举、SysDictionary
- **业务语义化**：对业务字段进行语义化命名，避免使用技术术语
- **HTML标签不换行**： html 标签不要换行，都写到一行

---

## 开发流程

### 1. 必读文档

阅读 `references/framework-tools.md`，了解：

- 核心 Hooks（useDataGrid、useDataEditor、useDataDetail、useArrayEditor 等）
- 通用组件（AppGridView、AppEditorWindow、AppPanel 等）
- 工具类（appGridFormatter、Notifier 等）

### 2. 确认开发模式

**用户已明确模式** → 直接进入下一步
**用户未明确模式** → 询问用户选择哪种模式


| 模式        | 特征                     |
| --------- | ---------------------- |
| **简单模式**  | 单文件、弹窗编辑、无复杂子表         |
| **高级模式**  | Mgr+Edit 双文件、详情页、有明细子表 |
| **行编辑模式** | 批量编辑表格行                |


### 3. 阅读模式文档

阅读对应模式的核心文档，理解完整开发步骤。

### 4. 开始开发

按照模式文档的步骤开发，期间按需查阅辅助参考文档。

---

## References 索引

### 核心设计范式


| 文档                                      | 说明                                        |
| --------------------------------------- | ----------------------------------------- |
| `references/crud-simple-mode.md`        | **CRUD 简单模式完整说明**（列表+弹窗）                  |
| `references/crud-advanced-mode-mgr.md`  | **CRUD 高级模式 - Mgr 入口页**（列表切换）             |
| `references/crud-advanced-mode-edit.md` | **CRUD 高级模式 - Edit 详情页**（HeroHeader+明细子表） |
| `references/row-editing-mode.md`        | **行编辑模式完整说明**（批量编辑子表）                     |


### 辅助参考


| 文档                                        | 说明                                  |
| ----------------------------------------- | ----------------------------------- |
| `references/framework-tools.md`           | **Framework 工具（必读）**                |
| `references/dto.md`                       | **DTO 定义规范（$action 字段）**            |
| `references/sub-component-development.md` | 子组件开发（Props设计+数据同步）                 |
| `references/api.md`                       | API 封装规范                            |
| `references/table-column-formatting.md`   | 表格列格式化                              |
| `references/dictionary.md`                | 字典范式：SysDictionary vs BizDictionary |
| `references/selector.md`                  | 选择器组件                               |
| `references/rich-cell-editing.md`         | 富单元格编辑                              |


---

## 常见问题速查


| 问题           | ✅ 正确做法                                                        | ❌ 错误做法                                     |
| ------------ | ------------------------------------------------------------- | ------------------------------------------ |
| **表格状态列**    | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` | 手写 `row.status === 'DRAFT' ? '草稿' : '已生效'` |
| **表格金额列**    | `:formatter="appGridFormatter.money()"`                       | 无格式化或手写格式化                                 |
| **状态判断**     | `XxxService.canEdit(row)` 或 `row.$action?.edit`               | 魔法字符串 `row.status === 'DRAFT'`             |
| **子组件刷新**    | `watch(() => props.order.version, ...)`                       | 子组件 watch props deep                       |
| **Props 设计** | 传递聚合根 DTO `:order="order"`                                    | 传递多个基础类型 `:id :name :code`                 |
| **列表空值**     | 空就空着，不加占位符                                                    | `|| '-'` 或 `?? '-'`                        |


---

## 代码目录结构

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

