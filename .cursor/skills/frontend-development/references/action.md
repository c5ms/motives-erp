# Action（后台控制前端按钮/交互）

## 场景与定位

Action（通常以 DTO 的 `$action` 字段返回）用于 **后台控制前端 GUI 的可操作性**，例如：

- 列表行按钮：提交/撤销/删除是否可点
- 详情页按钮：提交/撤销/删除是否可点
- 编辑入口：按钮是否可点、是否允许双击进入编辑（入口控制）

核心目标是让前端 **不写业务状态判断**，而是消费后端给出的 `$action` 来控制按钮与交互入口。

### 与后端对齐（设计思想）

后端每个聚合对应一个 `XxxActionChecker`：打开它即可集中看到**状态与 GUI 可操作项**的对应关系；这是**应用层**对按钮入口的编排，**不是**业务校验（业务规则仍在 Service 写方法里兜底）。详见后端 Skill：`backend-development/references/scenarios.md` 中「Action 场景」。

---

## 使用方式（前端）

### 1) 列表行按钮

```vue
<el-button :disabled="!row.$action?.delete" :icon="Delete" @click="handleDelete(row)"/>
<el-button :disabled="!row.$action?.revoke" :icon="RefreshLeft" @click="handleRevoke(row)">撤销</el-button>
```

### 2) 详情页流程按钮 + 编辑入口

```vue
<el-button :disabled="!detail.data?.$action?.submit" :icon="Upload" type="primary" @click="handleSubmit()">提交</el-button>

<el-button
  v-if="!detail.isEditing"
  :disabled="!detail.data?.$action?.edit"
  :icon="Edit"
  type="primary"
  @click="detail.startEdit()"
>编辑</el-button>
```

---

## 边界与分工（非常关键）

### Action 的边界（前后端都要遵守）

- Action 的计算只依赖 **数据本身状态（含必要字段）** + **当前用户信息**
- Action **不做复杂查询**、不做跨聚合推导
- Action **不是数据权限系统**，不承担“能看/不能看”的职责

### 为什么按钮放行了，后端还要校验？

Action 只负责“界面上是否允许用户发起该动作”的快速判断。

**真实的业务限制必须在后端写接口中再次校验**，尤其是需要其它上下文的约束（例如提交时 sku 不能为空、提交必须绑定报价、撤销时已排产/已采购不可撤销等）。

结论：**前端以 `$action` 控入口，后端以接口校验兜底，缺一不可**。

