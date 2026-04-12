# ERP 开发规范

## 一、核心原则（必读）

> **重要**：以下规则为硬性约束，AI 与开发者必须严格遵守。

### 1. 代码规范（量化标准）

| 规则 | 明确定义 | 验收标准 | 示例 |
|-----|---------|---------|------|
| **禁止硬编码值** | 不使用未定义的字符串/数值作为业务判断条件 | 所有状态/类型判断使用枚举或 SysDictionary | ✅ `status === CustomerStatus.DRAFT.name` <br> ❌ `status === "DRAFT"` |
| **注释规范** | 只注释复杂业务逻辑，避免冗余注释 | 注释只用于业务逻辑说明 | ✅ `// 含税金额 = 不含税价 × (1 + 税率)` <br> ❌ `// 循环遍历列表` |
| **语义化命名** | 业务变量名语义清晰，避免无意义缩写 | 变量名能表达业务含义 | ✅ `customerCode` <br> ❌ `code1` |

### 2. 输出规范

| 规则 | 说明 |
|-----|------|
| **简洁输出** | 优先使用符号、表格、列表、代码片段回答 |
| **禁止冗余** | 不添加"以下是内容"等前缀/后缀 |

---

## 二、系统架构（理解系统设计意图）

### 技术栈

| 层 | 技术 | 说明 |
|---|------|------|
| 前端框架 | Vue 3 + Element Plus + Vite | 组合式 API、企业级 UI |
| 后端框架 | Spring Boot + JPA | 领域模型驱动、懒加载 |
| 数据库 | MySQL | 稳定、索引性能好 |

### 分层架构图

```
┌────────────────────────────────────────────────────┐
│  前端（Vue 3 + Element Plus + Vite）                │
│                                                    │
│  application/                                      │
│  ├── view/          页面视图（manager/domain）      │
│  ├── api/           API 封装（按资源分文件）         │
│  ├── model/         DTO/Query/VO/Enums             │
│  ├── dictionary/    SysDictionary、BizDictionary   │
│  └── common/        共享常量                        │
│                                                    │
│  framework/        框架层（基础设施，禁止修改）       │
│  ├── component/    通用组件                        │
│  ├── util/         Hooks + 工具类                  │
│  └── layout/       布局组件                        │
└────────────────────────────────────────────────────┘
                        ↓ REST API
┌────────────────────────────────────────────────────┐
│  后端（Spring Boot + JPA）                          │
│                                                    │
│  application/                                      │
│  ├── controller/    REST 入口（参数校验、响应封装）  │
│  ├── service/       业务用例（事务控制、权限校验）   │
│  │   └── manager/   跨模块协调（复杂业务流程）       │
│  ├── model/         DTO/VO/Query/Command/Action    │
│  ├── converter/     实体 ↔ DTO 转换                │
│  └── actions/       操作权限定义                    │
│                                                    │
│  domain/           领域层（业务实体、业务规则）      │
│  ├── bulk/         大货模块                        │
│  ├── material/     物料模块                        │
│  ├── production/   生产模块                        │
│  └── sys/          系统模块                        │
│                                                    │
│  framework/        框架层（核心基类、工具类）        │
└────────────────────────────────────────────────────┘
```

### 分层职责与依赖规则

#### 前端分层

| 模块 | 职责 | ✅ 允许调用 | ❌ 禁止调用 | 禁止原因（因果锚点） |
|-----|------|----------|----------|---------------------|
| View | 页面渲染、用户交互 | Service、Api、Model、Framework | apiClient（应通过 Api） | Api 层封装 HTTP 请求，View 不应绕过 |
| Service | 权限判断、状态判断 | Model、Framework/Checks | Api、View | Service 只做判断逻辑，不应触发 API 请求 |
| Api | HTTP 请求封装 | apiClient、Model | View、Service | Api 是被调用方，不应反向调用 |
| Model | 纯数据定义（DTO/VO/Enums） | 无 | Api、View、Service | Model 是数据定义，不应触发任何操作 |
| Dictionary | 纯数据定义（字典） | 无 | Api、View、Service | Dictionary 是数据定义，不应触发任何操作 |
| Framework | 基础设施（组件、Hooks、工具） | 无 | Application 层 | Framework 是底层，不应反向依赖 Application |

#### 后端分层

| 模块 | 职责 | ✅ 允许调用 | ❌ 禁止调用 | 禁止原因（因果锚点） |
|-----|------|----------|----------|---------------------|
| Controller | REST 入口、参数校验 | Service | Repository、Manager | Repository 会绕过 Service 的业务校验和事务控制 |
| Service | 业务用例、事务控制 | Repository、Manager、Converter | EntityManager、其他 Service | EntityManager 会绕过 Repository 的统一查询封装；其他 Service 会导致循环依赖 |
| Manager | 跨模块协调、复杂流程 | Repository、Domain | Service、EntityManager | 会形成 Manager → Service → Manager 循环依赖 |
| Converter | 数据转换 | Domain、Model | Repository、Service、Manager | Converter 只负责数据转换，不应触发业务操作 |
| Domain | 业务实体、业务规则 | 无 | 所有应用层类 | Domain 是领域层，不应依赖应用层类 |

---

## 三、场景索引（按开发任务导航）

### 前端开发场景

| 场景 | 文档 | 说明 |
|------|------|------|
| 首次开发 | `doc/frontend/framework-tools.md` | Hooks 和组件 |
| 简单列表 | `doc/frontend/simple-list.md` | CRUD 模板 |
| 详情页 | `doc/frontend/detail-page.md` | 详情页开发 |
| 选择器 | `doc/frontend/selector.md` | 选择器组件 |
| 字典定义 | `doc/frontend/dictionary.md` | SysDictionary vs BizDictionary |
| 列格式化 | `doc/frontend/column-format.md` | 表格列格式化 |
| 常见问题 | `doc/frontend/common-patterns.md` | 速查表 |
| API 封装 | `doc/frontend/api.md` | API 规范 |

### 后端开发场景

| 场景 | 文档 | 典型案例 |
|------|------|---------|
| 创建实体 | `doc/backend/entity.md` | `Customer.java` |
| 业务用例 | `doc/backend/service.md` | `CustomerService.java` |
| REST API | `doc/backend/controller.md` | `CustomerController.java` |
| 定义 Model | `doc/backend/model.md` | DTO/VO/Query/Action |
| DTO 转换 | `doc/backend/converter.md` | `CustomerConverter.java` |
| 跨模块协调 | `doc/backend/manager.md` | `PurchaseManager.java` |
| 查询接口 | `doc/backend/query.md` | 动态查询构建 |
| 常见问题 | `doc/backend/common-patterns.md` | 事务控制、实体操作 |

---

<!-- gitnexus:start -->
# GitNexus — 代码智能

本项目已由 GitNexus 索引为 **motives-erp**。使用 GitNexus MCP 工具理解代码、评估影响、安全导航。

> 若 GitNexus 工具提示索引过期，先在终端运行 `npx gitnexus analyze`

## 必须执行

- **编辑任何符号前，必须运行影响分析**：`gitnexus_impact({target: "symbolName", direction: "upstream"})`，并报告影响范围
- **提交前，必须运行变更检测**：`gitnexus_detect_changes()`，验证变更只影响预期符号

## 工具速查

| 工具 | 使用场景 |
|-----|---------|
| `query` | 概念搜索 |
| `context` | 单符号 360° 视图 |
| `impact` | 编辑前影响分析 |
| `detect_changes` | 提交前变更检测 |
| `rename` | 安全多文件重命名 |

## 资源

| 资源 | 用途 |
|-----|------|
| `gitnexus://repo/motives-erp/context` | 代码库概览 |
| `gitnexus://repo/motives-erp/processes` | 所有执行流 |

<!-- gitnexus:end -->