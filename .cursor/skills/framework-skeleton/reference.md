# 框架抽取参考：通用 vs 业务划分

## 0. 指令解析与输出路径

用户指令常见形式：「用 framework-skeleton 创建/创建一个新的空白项目，叫做 X，用来实现 Y。放到 Z」。

- **项目名**：X（如 motives-ai）
- **目标目录**：Z（如 /Users/wangzc/codes_motives）
- **目标业务**：Y（如 AI辅助工具平台），用于 demo 场景选取
- **输出根路径**：`Z/X`（如 /Users/wangzc/codes_motives/motives-ai）
- **子模块**：`Z/X/X-service`、`Z/X/X-ui`、`Z/X/.cursor/skills`

---

## 1. 通用 vs 业务划分规则

### 后端

| 类型 | 范围 | 说明 |
|------|------|------|
| **通用** | `com.motiveschina.erp.framework.*` | 领域基类、Repository 基类、Specifications、安全、Web、异常处理、日志、文件、字典抽象 |
| **通用** | `com.motiveschina.erp.config.*`、`MotivesConfigure`、`MotivesProperties` | 全局配置 |
| **通用** | `ErpApplication`、`pom.xml`、`bootstrap.yml` | 启动类与构建配置 |
| **通用** | `application.service.infrastructure`（SerialGenerator、FileManager 等） | 支撑能力 |
| **业务** | `domain.bulk`、`domain.material`、`domain.develop`、`domain.inventory`、`domain.customs`、`domain.production`、`domain.delivery` | 业务领域 |
| **业务** | `domain.sys` 中业务强绑定 | Customer、Factory、Supplier、Style、Clause、Comment 等 |
| **通用/最小** | `domain.sys.serial`、`domain.sys.dictionary`（BizDict）、`domain.sys.file` | 框架依赖的基础能力，可保留或抽象为 starter |

### 前端

| 类型 | 范围 | 说明 |
|------|------|------|
| **通用** | `src/framework/*` | 组件、工具、布局、主题 |
| **通用** | `main.ts`、`App.vue`、`index.html`、`vite.config.*`、`tailwind.config.*`、`package.json` | 入口与构建 |
| **通用** | `router` 基架、`Application.ts` 结构 | 路由与应用创建逻辑（菜单内容替换为 demo） |
| **业务** | `application.view.manager.*`、`application.view.domain.*` | 业务页面 |
| **业务** | `application.api.*`（除 baseApi/useApiClient） | 业务接口 |
| **业务** | `application.model.dto`、`query`、`vo`、`enums`、`dictionary` 中业务相关 | 业务模型 |
| **通用** | `application.common.const`（SystemFormats、SystemDefaults、SystemPages） | 常量，保留结构 |
| **通用** | `application.model.dictionary` 的 Dictionary 抽象、SysDictionary 注册机制 | 字典框架 |

### Skills

| 类型 | 内容 |
|------|------|
| **通用** | 前端开发、后端开发、UML、重构、代码评审（不依赖具体业务实体名） |
| **可替换** | examples 中的 Customer、Factory、BulkOrder 等，可改为 demo 业务名 |

---

## 2. 复制清单（按目录）

### 后端必须复制

```
motives-erp-service/
├── pom.xml
├── src/main/java/com/motiveschina/
│   ├── ErpApplication.java
│   └── erp/
│       ├── framework/**          # 整包
│       └── config/**             # 若有独立 config 包
├── src/main/resources/
│   ├── bootstrap.yml
│   ├── application*.yml / application*.properties
│   └── META-INF/                 # 若有
```

### 后端按需保留（最小可运行）

- `domain.sys.serial`：单号生成
- `domain.sys.dictionary`：业务字典（BizDict）
- `application.service.infrastructure.SerialGenerator`
- 对应 Repository 实现、表结构

若希望「零业务」启动：用空表或 H2，移除对业务实体的扫描/依赖。

### 前端必须复制

```
motives-erp-ui/
├── package.json
├── vite.config.ts
├── index.html
├── tailwind.config.* / postcss.*
├── src/
│   ├── main.ts
│   ├── App.vue
│   ├── framework/**              # 整目录
│   ├── router/**                 # 路由结构
│   └── application/
│       ├── common/const.ts       # 结构保留
│       └── AppDescriptor.ts      # 菜单改为 demo 入口
```

### 前端按需保留

- `application.model.dictionary` 的 Dictionary、SysDictionary 注册机制
- `application/common/const.ts` 中 SystemFormats、SystemDefaults、SystemPages

### Skills 复制

```
.cursor/skills/
├── 前端开发/
├── 后端开发/
├── UML/
├── 重构/
├── 代码评审/
AGENTS.md
.cursor/rules/project_rules.mdc
```

---

## 3. 包名/项目名替换

从用户指令解析出 `{项目名}`（如 motives-ai），复制后替换：

| 原值 | 替换为 | 示例 |
|------|--------|------|
| `com.motiveschina.erp` | `com.motiveschina.{项目名}`（驼峰，去掉中划线） | `com.motiveschina.motivesai` |
| `ErpApplication` | `{项目名}Application`（驼峰） | `MotivesAiApplication` |
| `motives-erp-service` | `{项目名}-service` | `motives-ai-service` |
| `motives-erp-ui` | `{项目名}-ui` | `motives-ai-ui` |

项目名含中划线（如 motives-ai）时，包名用驼峰（motivesai）；含多词可合并（如 ai-tools → aitools）。

---

## 4. 编译/启动常见问题

- **后端**：业务 Controller/Service 被 `@ComponentScan` 扫到 → 暂时删除或移到 `exclude`。
- **后端**：数据源/Redis 等外置依赖 → 提供 `application-dev.yml` 简化版或 H2 配置。
- **前端**：`AppDescriptor` 引用业务 Mgr → 改为 demo 页或 404 占位。
- **前端**：api/model 引用不存在 → 删除对应 import 或提供 stub。
