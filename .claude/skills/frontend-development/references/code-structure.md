# 代码结构

前端工程 `motives-erp-ui`，源码在 `src` 下，业务代码在 **application**，通用能力在 **framework**。

## 目录结构

| 目录 | 职责 | 说明 |
|------|------|------|
| `application/view/manager` | 列表入口 | 每个业务一个 `XxxMgr.vue`，如 `CustomerMgr.vue`、`BulkOrderMgr.vue` |
| `application/view/domain/*` | 详情与子组件 | `XxxEdit.vue`（详情页）+ 子面板（如 `XxxItems.vue`） |
| `application/view/support` | 可复用组件 | 选择器、链接、单元格等 |
| `application/view/common` | 通用布局 | HeroHeader、HeroStat 等 |
| `application/common` | 共享常量等 | **`const.ts`**：前端常量统一放此文件（命名导出）；另有 `permissions.ts` 等 |
| `application/api` | API 封装 | 按资源分文件，如 `bulkOrderApi.ts`；写法见 `references/api-layer.md` |
| `application/model` | DTO/Query/VO/Enums | 一个聚合根一个文件，全部命名导出 |
| `application/dictionary` | 字典定义 | SysDictionary（系统枚举）、BizDictionary（业务字典） |
| `application/service` | 前端业务规则 | `XxxService.canEdit`、`canSubmit`、`canDelete` |
| `framework` | 核心框架层 | layout、component、util，业务代码只依赖 framework |

## Layout 层级

```
AppLayout（顶层，菜单 + router-view）
  └─ AppPage（页面级，导航条 + #buttons + main slot）
       ├─ Mgr: <app-grid-view>
       └─ Edit: <hero-header> + <app-panel>
```

## 单业务一条线

```
Mgr（入口）→ API → 后端
  ├─ 列表：useDataGrid + useDataGridParams
  └─ 编辑：useDataEditor 或 useOpenById

详情 Edit → API → 后端
  ├─ 主信息：useDataDetail
  └─ 子面板：props 接收主数据，emit('saved')
```
