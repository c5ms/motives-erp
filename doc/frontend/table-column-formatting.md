# 表格列格式化

> **应用场景**：列表页表格列渲染、格式化

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 禁止手写格式化函数 | 使用 `appGridFormatter` |
| 列表空值默认留空 | 不要批量加 `-` 占位符 |
| 关联对象用 prop 路径 | `prop="customer.shortName"` |

---

## appGridFormatter 方法速查

### 链接与导航

| 方法 | 用途 | 示例 |
|------|------|------|
| `link(handler)` | 可点击链接 | `:formatter="appGridFormatter.link(handleOpen)"` |

### 字典与状态

| 方法 | 用途 | 示例 |
|------|------|------|
| `dict(dictionary)` | 字典渲染 | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` |
| `yesOrNo()` | 是/否标签 | `:formatter="appGridFormatter.yesOrNo()"` |
| `onTrue(label, type?)` | 布尔标签 | `:formatter="appGridFormatter.onTrue('已审核', 'success')"` |

### 日期与时间

| 方法 | 用途 | 示例 |
|------|------|------|
| `date(format)` | 日期格式化 | `:formatter="appGridFormatter.date()"` |
| `timeAge()` | 相对时间 | `:formatter="appGridFormatter.timeAge()"` |

### 数字与金额

| 方法 | 用途 | 示例 |
|------|------|------|
| `number(digits?)` | 数字格式化 | `:formatter="appGridFormatter.number(2)"` |
| `percent(digits?)` | 百分比 | `:formatter="appGridFormatter.percent()"` |
| `money()` | 金额（固定币种） | `:formatter="appGridFormatter.money()"` |
| `moneyFromRow(getCurrency)` | 金额（动态币种） | `:formatter="appGridFormatter.moneyFromRow((row) => row.currency)"` |

### 文本处理

| 方法 | 用途 | 示例 |
|------|------|------|
| `prefix(text)` | 添加前缀 | `:formatter="appGridFormatter.prefix('¥')"` |
| `suffix(text)` | 添加后缀 | `:formatter="appGridFormatter.suffix('%')"` |
| `array(splitter?)` | 数组显示 | `:formatter="appGridFormatter.array(', ')"` |
| `onEmpty(label)` | 空值显示 | `:formatter="appGridFormatter.onEmpty('暂无')"` |

---

## 关联对象显示

```vue
<!-- ✅ 正确：prop 路径 -->
<el-table-column label="客户" prop="customer.shortName"/>

<!-- ❌ 错误：手写 formatter -->
<el-table-column label="客户" :formatter="row => row.customer?.shortName"/>
```

---

## 空值处理规则

| 场景 | 做法 |
|------|------|
| 默认情况 | 空就空着，不加占位符 |
| 需求明确要求 | `appGridFormatter.onEmpty('暂无')` 或 `dict(..., '未设置')` |
| **禁止** | `|| '-'` 或 `?? '-'` 批量加占位符 |

---

## 常见错误

| ❌ 错误做法 | ✅ 正确做法 |
|-----------|-----------|
| 手写 formatter | `appGridFormatter.dict(...)` |
| 金额列无格式化 | `appGridFormatter.money()` |
| 魔法字符串比较状态 | `row.$action?.edit` |
| 批量加 `-` 占位符 | 空就空着 |