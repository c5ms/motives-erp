# 常见问题速查

> **应用场景**：前端开发常见问题的标准做法

---

## 表格列格式化

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 状态列 | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` | 手写 `row.status === 'DRAFT' ? '草稿' : '已生效'` |
| 金额列 | `:formatter="appGridFormatter.money()"` | 无格式化或手写格式化 |
| 布尔列 | `:formatter="appGridFormatter.onTrue('是', 'success')"` | `row.isBulk ? '是' : '否'` |
| 空值 | 空就空着，不加占位符 | `\|\| '-'` 或 `?? '-'` |

---

## 状态判断

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 按钮权限 | `XxxService.canEdit(row)` 或 `row.$action?.edit` | 魔法字符串 `row.status === 'DRAFT'` |
| 多状态按钮 | `v-if="XxxService.canSubmit(row)"` | `:disabled="row.status !== 'DRAFT'"` |

---

## 子组件开发

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| Props 设计 | 传递聚合根 DTO `:order="order"` | 传递多个基础类型 `:id :name :code` |
| 数据同步 | `watch(() => props.order.version, ...)` | 子组件 watch props deep |
| 刷新通知 | `emit('saved')` 触发父组件刷新 | 子组件调用父组件方法 |

---

## 列表/详情切换

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 列表页显示 | `v-show="!id"` | `v-if="!id"`（会重新渲染） |
| 详情页显示 | `v-if="id"` | `v-show="id"` |
| 返回列表 | `@deleted="backToList"` | 手写 router.push |
| 创建后 | `openById(saved.id)` 直接打开详情页 | 关闭弹窗，留在列表页 |

---

## 操作按钮

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 确认操作 | `await Notifier.messageConfirm('确定删除？')` | 直接执行 |
| 加载状态 | `editor.startWriting()` + `finally { editor.finishWriting() }` | 只有 try-catch |
| 刷新列表 | 操作后 `await query()` | 不刷新 |

---

## 表单校验

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 必填校验 | `:rules="[{required:true, message:'XXX必填'}]"` | 只用 `required` 属性 |
| 校验触发 | `await formRef.value?.validate()` | 不校验直接保存 |

---

## 选择器使用

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 双向绑定 | `v-model="dto.customerId" v-model:customer="dto.customer"` | 只绑定 ID，关联对象手动赋值 |
| 关联预填 | `@select="handleSelect"` 在 handler 中预填 | 选择器内直接修改 |

---

## 布尔列格式化对比

| 方法 | 适用场景 | 示例 |
|------|---------|------|
| `onTrue('是', 'success')` | 单一布尔值，成功状态显示绿色标签 | `:formatter="appGridFormatter.onTrue('是', 'success')"` |
| `yesOrNo()` | 单一布尔值，是/否二选一 | `:formatter="appGridFormatter.yesOrNo()"` |
| checkbox | 可编辑布尔值，需要交互 | `<el-checkbox v-model="row.isBulk"/>` |