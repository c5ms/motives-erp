# ERP

## 项目介绍

服装外贸公司 ERP 系统。技术参考：《软件设计的哲学》《代码整洁之道》《架构整洁之道》

## 项目结构

### 技术栈

| 层 | 技术 |
|---|------|
| 前端 | Vue 3 + Element Plus + Vite |
| 后端 | Spring Boot + JPA |

### 目录结构

**前端**：

```
motives-erp-ui/src/
├── application/                     # 应用层（业务代码）
│   ├── view/                        # 页面视图
│   │   ├── manager/                 # 列表入口：XxxMgr.vue
│   │   ├── domain/                  # 详情与子组件：XxxEdit.vue + 子面板
│   │   ├── common/                  # 通用组件：HeroHeader、HeroStat
│   │   └── support/                 # 可复用组件：选择器、链接
│   ├── api/                         # API 封装：按资源分文件
│   ├── model/                       # DTO/Query/VO/Enums
│   ├── dictionary/                  # 字典定义：SysDictionary、BizDictionary
│   └── common/                      # 共享常量：const.ts
│
└── framework/                       # 框架层（基础设施）
    ├── component/                   # 通用组件
    ├── util/                        # Hooks + 工具类
    └── layout/                      # 布局组件
```

**后端**：

```
motives-erp-service/src/main/java/com/motiveschina/erp/
├── domain/                          # 领域层
│   ├── bulk/                        # 大货模块
│   ├── material/                    # 物料模块
│   ├── production/                  # 生产模块
│   └── sys/                         # 系统模块
│
├── application/                     # 应用层
│   ├── controller/                  # Controller（REST 入口）
│   ├── service/                     # Service（用例入口）
│   │   └── manager/                 # Manager（跨模块协调）
│   ├── model/                       # Model（DTO/VO/Query/Command）
│   ├── converter/                   # Converter（实体↔DTO转换）
│   └── actions/                     # Action（操作权限定义）
│
└── framework/                       # 框架层（基础设施）
    ├── core/                        # 核心基类
    └── utils/                       # 工具类
```

---

## 开发命令

### 前端（motives-erp-ui/）

| 命令 | 说明 |
|------|------|
| `npm run dev` | 启动开发服务器 |
| `npm run build` | 构建生产版本 |
| `npm run preview` | 预览构建结果 |

### 后端（motives-erp-service/）

| 命令 | 说明 |
|------|------|
| `./mvnw compile` | 编译源码 |
| `./mvnw package` | 打包（生成 jar） |
| `./mvnw spring-boot:run` | 运行应用 |
| `./mvnw clean package -DskipTests` | 跳过测试打包 |

---

## 核心开发要求

- **禁止魔法值**：使用 const、枚举、SysDictionary
- **精简注释**：必要注释，业务含义
- **语义化命名**：业务字段语义化，避免技术术语
- **简单输出**：优先使用符号/表格/列表/代码片段来回答，而不是大段的描述文字
---

## 前端开发场景索引

| 场景 | 文档 |
|------|------|
| 首次开发 | `doc/frontend/framework-tools.md` |
| 简单列表 | `doc/frontend/simple-list.md` |
| 列表+详情 | `doc/frontend/list-detail.md` |
| 详情页 | `doc/frontend/detail-page.md` |
| 卡片列表 | `doc/frontend/card-list.md` |
| 行编辑 | `doc/frontend/row-edit.md` |
| 子面板 | `doc/frontend/sub-panel.md` |
| 跨页面操作 | `doc/frontend/quick-action.md` |
| 复制操作 | `doc/frontend/copy-operation.md` |
| 多状态操作 | `doc/frontend/multi-status.md` |
| 定义 DTO | `doc/frontend/dto.md` |
| 封装 API | `doc/frontend/api.md` |
| 列格式化 | `doc/frontend/column-format.md` |
| 选择器 | `doc/frontend/selector.md` |
| 富单元格 | `doc/frontend/rich-cell.md` |
| 字典定义 | `doc/frontend/dictionary.md` |
| 菜单注册 | `doc/frontend/menu-registration.md` |
| 常见问题速查 | `doc/frontend/common-patterns.md` |

---

## 后端开发场景索引

| 场景 | 文档 |
|------|------|
| 创建实体 | `doc/backend/entity.md` |
| 业务用例 | `doc/backend/service.md` |
| REST API | `doc/backend/controller.md` |
| 定义 Model | `doc/backend/model.md` |
| DTO 转换 | `doc/backend/converter.md` |
| 跨模块协调 | `doc/backend/manager.md` |
| 查询接口 | `doc/backend/query.md` |
| 常见技术方案 | `doc/backend/common-patterns.md` |

---

## 分层依赖规则

| 调用方 | 允许调用 | 禁止调用 |
|--------|---------|---------|
| **Controller** | Service | Repository、Manager、Converter、Domain |
| **Service** | Repository、Manager、Converter、Domain | Controller、其他 Service、EntityManager |
| **Manager** | Repository、Domain | Service、EntityManager |
| **Converter** | Domain、Model | Repository、Service、Manager,Converter |
| **Domain（实体）** | 无 | 所有应用层类 |

---

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **motives-erp**. Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

> If any GitNexus tool warns the index is stale, run `npx gitnexus analyze` in terminal first.

## Always Do

- **MUST run impact analysis before editing any symbol.** Run `gitnexus_impact({target: "symbolName", direction: "upstream"})` and report the blast radius to the user.
- **MUST run `gitnexus_detect_changes()` before committing** to verify your changes only affect expected symbols.

## Tools Quick Reference

| Tool | When to use |
|------|-------------|
| `query` | Find code by concept |
| `context` | 360-degree view of one symbol |
| `impact` | Blast radius before editing |
| `detect_changes` | Pre-commit scope check |
| `rename` | Safe multi-file rename |

## Resources

| Resource | Use for |
|----------|---------|
| `gitnexus://repo/motives-erp/context` | Codebase overview |
| `gitnexus://repo/motives-erp/processes` | All execution flows |

<!-- gitnexus:end -->