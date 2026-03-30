# 注册新菜单

顶部菜单与路由由 **`application/AppDescriptor.ts`** 中的 `createApplication({ menus: [...] })` 统一配置；`framework/util/Application.ts` 会根据菜单项 **`path` + `component` 同时存在** 自动生成 Vue Router 记录（仅有 `path`、无 `component` 的项不会注册路由，可用于占位或外链场景）。

## 步骤

1. **路由名常量**（与权限、快捷跳转一致时必填）  
   在 `application/common/const.ts` 的 `SystemPages` 中增加一项，值为稳定字符串（多为 `xxx.yyy.manager` 风格），与后端权限码对齐时以后端为准。

2. **页面组件**  
   实现或引入列表/详情入口组件（通常为 `application/view/manager/XxxMgr.vue`）。

3. **在 `AppDescriptor.ts` 中挂菜单**  
   - `import` 对应 Vue 组件。  
   - 在合适分组的 `children` 中追加一项，字段含义见下表。

## 菜单项字段

| 字段 | 说明 |
|------|------|
| `label` | 菜单显示文案；同时写入路由 `meta.title`（浏览器标题依赖此值）。 |
| `name` | 路由 `name`，**建议**使用 `SystemPages.xxx`，便于 `router.push({ name })` 与权限对应。 |
| `path` | Hash 路由路径，习惯与组件名一致，如 `"/CustomerMgr"`（勿与现有项重复）。 |
| `component` | 页面组件；与 `path` 成对出现才会生成路由。 |
| `icon` | 可选；子项少用，分组常用 `markRaw(某 Element Plus 图标)`。 |
| `isDeveloping` | 可选；`true` 时菜单灰显且不可点；生产环境且 `noDevMenu` 为真时会整组过滤掉含开发项的空组（见 `Application.menus`）。 |
| `permission` | 可选；`useAuth` 为真时由 `Application.checkPermission` 设置 `isForbidden`（`Menu` 类型见 `framework/util/Menu.ts`）。 |

## 分组菜单

一级为分组：含 `label`、`icon`、`children`，**无** `path`/`component`。在对应分组的 `children` 里追加子项即可；新分组仿照现有块复制并改 `label`/`icon`/`children`。

## 与布局的关系

`App.vue` 将 `application.menus` 传给 `AppLayout`；点击菜单时优先 `router.push({ name: menu.name })`，否则走 `path`（见 `framework/layout/AppLayout.vue`）。

## 校验清单

- [ ] `SystemPages` 已加（若需统一路由名或对接权限）。  
- [ ] `path` 唯一，`name` 与路由表不冲突。  
- [ ] 子项同时提供了 `path` 与 `component`（需要可访问页面时）。  
- [ ] 生产可见性：`isDeveloping` 与 `noDevMenu` 是否符合预期。
