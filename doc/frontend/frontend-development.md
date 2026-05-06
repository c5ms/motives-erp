# 前端开发思考流程

> **定位**：前端开发前的思考准则 + 设计规范 + 实现约束
> 
> **应用场景**：开发页面组件、业务组件、支持组件、单元格组件

***

## 一、开发思考流程（必读）

> **重要**：开发前必须按此顺序思考，不可跳跃。

### 1. 确定目标
- **业务目标**：这个功能解决什么业务问题？
- **技术目标**：需要哪些组件、API、状态？

### 2. 组件设计
- **组件层级**：使用"四层判断流程"
  - 独立页面？ → 页面组件（XxxMgr.vue / XxxDetail.vue）
  - 业务逻辑片段？ → 业务组件（XxxForm.vue / XxxTable.vue）
  - 通用选择器？ → 支持组件（XxxSelect.vue / XxxWindow.vue）
  - 单个字段渲染？ → 单元格组件（XxxCell.vue）

### 3. Props设计
- **数据Props**：组件需要哪些数据？（dto、list、selectedId）
- **事件Props**：组件需要触发哪些事件？（@save、@submit、@cancel）
- **配置Props**：组件需要哪些配置？（readonly、showAction、mode）

### 4. 状态管理
- **本地状态**：组件内部状态（使用 ref/reactive）
- **全局状态**：跨组件共享状态（使用 store）
- **异步状态**：API加载状态（使用 useDataGrid/useDataEditor/useDataDetail）

### 5. API封装
- **查询API**：列表查询（query）
- **搜索API**：关键词搜索（search）
- **保存API**：创建/更新（save）
- **删除API**：删除（delete）
- **提交API**：业务提交（submit/approve/revoke）

### 6. 自我审查
- **检查清单**：见 AGENTS.md 第五章"代码完成检查清单"
- **必须执行**：`npm run typecheck`

***

## 二、组件层级规范

### 1. 页面组件

| 规则 | 说明 |
|------|------|
| 单文件模式 | 一个 XxxMgr.vue 或 XxxDetail.vue 包含完整功能 |
| 使用 Hooks | useDataGrid（列表）、useDataEditor（编辑）、useDataDetail（详情） |
| 权限判断 | 使用 Checks.canXxx(dto.$action) 控制按钮权限 |

### 2. 业务组件

| 规则 | 说明 |
|------|------|
| Props驱动 | 通过 Props 接收数据，通过 emit 触发事件 |
| 数据同步 | 使用 watch + emit 保持数据同步 |
| 不依赖 API | 业务组件不直接调用 API，由父组件负责 |

### 3. 支持组件

| 规则 | 说明 |
|------|------|
| 双向绑定 | v-model 绑定选中的 ID |
| 关联预填 | 选中后自动填充关联对象信息 |
| 关联显示 | 显示选中对象的名称/编码 |

### 4. 单元格组件

| 规则 | 说明 |
|------|------|
| 简单渲染 | 只负责单个字段的渲染 |
| Props最小化 | 只接收必要的 Props（value、dto、readonly） |
| 不触发事件 | 单元格组件不触发 emit，由父组件处理 |

***

## 三、Props设计规范

### 1. 数据Props

| Props | 类型 | 说明 |
|-------|------|------|
| dto | XxxDto | 业务对象数据 |
| list | XxxDto[] | 列表数据 |
| selectedId | Long | 选中的ID |
| loading | boolean | 加载状态 |

### 2. 事件Props

| emit | 参数 | 说明 |
|------|------|------|
| @save | dto | 保存事件 |
| @submit | id | 提交事件 |
| @cancel | 无 | 取消事件 |
| @refresh | 无 | 刷新事件 |
| @select | dto | 选择事件 |

### 3. 配置Props

| Props | 类型 | 默认值 | 说明 |
|-------|------|--------|------|
| readonly | boolean | false | 只读模式 |
| showAction | boolean | true | 显示操作按钮 |
| mode | 'create' \| 'edit' \| 'view' | 'view' | 组件模式 |

***

## 四、状态管理规范

### 1. 本地状态

| 场景 | 使用 | 示例 |
|------|------|------|
| 表单数据 | ref | `const form = ref<XxxDto>({})` |
| 列表数据 | ref | `const list = ref<XxxDto[]>([])` |
| 选中状态 | ref | `const selectedId = ref<number>()` |

### 2. 全局状态

| 场景 | 使用 | 说明 |
|------|------|------|
| 用户信息 | store | 全局共享，多处使用 |
| 权限信息 | store | 全局共享，多处使用 |
| 配置信息 | store | 全局共享，多处使用 |

### 3. 异步状态

| 场景 | Hook | 说明 |
|------|------|------|
| 列表查询 | useDataGrid | 自动管理加载/分页/刷新 |
| 表单编辑 | useDataEditor | 自动管理加载/保存/校验 |
| 详情查看 | useDataDetail | 自动管理加载/刷新 |

***

## 五、API封装规范

### 1. 标准API方法

| 方法 | 路由 | 说明 |
|------|------|------|
| query | Xxx.query | 分页查询 |
| search | Xxx.search | 关键词搜索 |
| getById | Xxx.getById | 按ID查询 |
| save | Xxx.save | 创建/更新 |
| delete | Xxx.delete | 删除 |
| submit | Xxx.submit | 提交 |
| approve | Xxx.approve | 审批通过 |
| revoke | Xxx.revoke | 撤销 |

### 2. API封装示例

```typescript
export const materialApi = {
  query: (query: MaterialQuery, pageable: Pageable) => 
    get<PageResult<MaterialDto>>('Material.query', { ...query, ...pageable }),
  
  save: (dto: MaterialDto) => 
    post<MaterialDto>('Material.save', dto),
  
  submit: (id: number) => 
    post<MaterialDto>('Material.submit', { id })
}
```

***

## 六、常见问题

| 问题 | 回答 |
|------|------|
| **组件应该依赖API吗？** | ❌ 业务组件不应依赖API，由父组件负责调用API |
| **Props应该传整个dto吗？** | ✅ 传整个dto，保持数据完整性和一致性 |
| **状态应该用ref还是reactive？** | ✅ 推荐ref，更明确且易于理解 |
| **emit应该传什么参数？** | ✅ 传业务对象（dto）或ID，不传技术参数 |
| **单元格组件需要状态吗？** | ❌ 单元格组件不需要状态，只负责渲染 |