# 子组件开发

> **应用场景**：开发详情页子组件、明细面板等子组件

---

## 核心规则

| 规则 | 说明 |
|------|------|
| Props 传递聚合根 DTO | `:xxx="xxx"`，不传多个基础类型 |
| watch version 感知变化 | `watch(() => props.xxx.version, ...)` |
| 通过 emit 通知父组件 | `emit('saved')` 触发父组件刷新 |

---

## Props 设计规范

| ❌ 错误做法 | ✅ 正确做法 |
|-----------|-----------|
| `:id :name :code :status` | `:xxx="xxx"` |
| 传递多个基础类型 props | 传递聚合根 DTO |

---

## 数据同步规范

```typescript
// ✅ 首选：watch version（性能好，语义清晰）
watch(() => props.xxx.version, () => {
  initial(props.xxx.items || [])
})

// ❌ 禁止：getter 模式单独使用
const { rows } = useArrayEditor(() => props.xxx.items ?? [])  // 错误
```

---

## 父组件通信

```vue
<!-- 父组件 -->
<xxx-items :xxx="detail.data" @saved="load"/>

<!-- 子组件 -->
<script setup lang="ts">
const emit = defineEmits<{
  saved: []  // 保存后通知父组件刷新
}>()

const saveAll = async () => {
  emit('saved')
}
</script>
```

---

## 常用 emit 事件

| 事件 | 说明 |
|------|------|
| `saved` | 保存成功，通知父组件刷新 |
| `changed` | 数据变更 |
| `deleted` | 删除成功 |