# 常见问题速查

> **应用场景**：前端开发常见问题的标准做法

---

## 表格列格式化

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| 状态列 | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` | 手写 `row.status === 'DRAFT' ? '草稿' : '已生效'` | 手写判断违反"禁止硬编码值"，且无法统一修改状态标签样式 |
| 金额列 | `:formatter="appGridFormatter.money()"` | 无格式化 | 无格式化会导致金额显示不一致（如 1000 vs 1,000） |
| 布尔列 | `:formatter="appGridFormatter.onTrue('是', 'success')"` | `row.isBulk ? '是' : '否'` | 手写判断违反"禁止硬编码值" |
| 空值 | 空就空着，不加占位符 | `\|\| '-'` 或 `?? '-'` | 通用占位符会让表格视觉杂乱，仅在需求明确要求时使用 |

---

## 状态判断

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| 按钮权限 | `XxxService.canEdit(row)` 或 `row.$action?.edit` | `row.status === 'DRAFT'` | 直接判断状态违反"禁止硬编码值"，且无法统一修改权限逻辑 |
| 多状态按钮 | `v-if="XxxService.canSubmit(row)"` | `:disabled="row.status !== 'DRAFT'"` | 多状态判断应集中到 Service 方法，便于维护 |

---

## 子组件开发

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| Props 设计 | 传递聚合根 DTO `:order="order"` | 传递多个基础类型 `:id :name :code` | 传递 DTO 减少 Props 数量，便于扩展 |
| 数据同步 | `watch(() => props.order.version, ...)` | 子组件 watch props deep | watch version 避免 deep watch 性能问题 |
| 刷新通知 | `emit('saved')` 触发父组件刷新 | 子组件调用父组件方法 | emit 保持单向数据流，便于调试 |

---

## 列表/详情切换

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| 列表页显示 | `v-show="!id"` | `v-if="!id"` | v-if 会销毁重建，v-show 保持状态 |
| 详情页显示 | `v-if="id"` | `v-show="id"` | 详情页用 v-if 按需加载，减少内存占用 |
| 返回列表 | `@deleted="backToList"` | 手写 router.push | useOpenById 提供 backToList，代码简洁 |
| 创建后 | `openById(saved.id)` 直接打开详情页 | 关闭弹窗，留在列表页 | 直接打开详情页符合用户预期 |

---

## 操作按钮

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| 确认操作 | `await Notifier.messageConfirm('确定删除？')` | 直接执行 | 确认操作防止误删 |
| 加载状态 | `editor.startWriting()` + `finally { editor.finishWriting() }` | 只有 try-catch | 加载状态提供用户反馈，finally 确保状态恢复 |
| 刷新列表 | 操作后 `await query()` | 不刷新 | 刷新列表让用户看到最新数据 |

---

## 表单校验

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| 必填校验 | `:rules="[{required:true, message:'XXX必填'}]"` | 只用 `required` 属性 | rules 提供自定义错误提示 |
| 校验触发 | `await formRef.value?.validate()` | 不校验直接保存 | validate 确保数据完整性 |

---

## 选择器使用

| 问题 | ✅ 正确做法 | ❌ 错误做法 | 原因（因果说明） |
|-----|-----------|-----------|----------------|
| 双向绑定 | `v-model="dto.customerId" v-model:customer="dto.customer"` | 只绑定 ID，关联对象手动赋值 | 双向绑定自动同步 ID 和对象 |
| 关联预填 | `@select="handleSelect"` 在 handler 中预填 | 选择器内直接修改 | handler 预填逻辑清晰，便于调试 |

---

## 布尔列格式化对比

| 方法 | 适用场景 | 示例 | 原因 |
|-----|---------|------|------|
| `onTrue('是', 'success')` | 单一布尔值，成功状态显示绿色标签 | `:formatter="appGridFormatter.onTrue('是', 'success')"` | 成功状态用绿色标签，视觉一致 |
| `yesOrNo()` | 单一布尔值，是/否二选一 | `:formatter="appGridFormatter.yesOrNo()"` | 是/否二选一场景 |
| checkbox | 可编辑布尔值，需要交互 | `<el-checkbox v-model="row.isBulk"/>` | checkbox 支持交互编辑 |