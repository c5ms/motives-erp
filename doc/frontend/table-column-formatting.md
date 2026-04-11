# 表格列格式化

> **应用场景**：列表页表格列渲染、格式化

---

## 核心规则

1. **禁止手写格式化函数**
2. **统一使用 `appGridFormatter`**
3. **列表空值默认留空**，不要批量加 `-` 占位符

---

## appGridFormatter 方法速查（14个方法）

### 链接与导航

| 方法 | 参数 | 用途 | 示例 |
|------|------|------|------|
| `link` | `(handler)` | 可点击链接 | `:formatter="appGridFormatter.link(handleOpen)"` |

### 字典与状态

| 方法 | 参数 | 用途 | 示例 |
|------|------|------|------|
| `dict` | `(dictionary, empty?)` | 字典值渲染（带标签样式） | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` |
| `yesOrNo` | `(yes?, no?, yesIsWarning?)` | 是/否标签 | `:formatter="appGridFormatter.yesOrNo()"` |
| `onTrue` | `(label, type?)` | 布尔值标签（true 时显示） | `:formatter="appGridFormatter.onTrue('已审核', 'success')"` |

### 日期与时间

| 方法 | 参数 | 用途 | 示例 |
|------|------|------|------|
| `date` | `(format)` | 日期格式化 | `:formatter="appGridFormatter.date(SystemFormats.date)"` |
| `timeAge` | `()` | 相对时间（多久之前） | `:formatter="appGridFormatter.timeAge()"` |

### 数字与金额

| 方法 | 参数 | 用途 | 示例 |
|------|------|------|------|
| `number` | `(digits?)` | 数字格式化 | `:formatter="appGridFormatter.number(2)"` |
| `percent` | `(digits?)` | 百分比格式化（自动添加%） | `:formatter="appGridFormatter.percent()"` |
| `money` | `(currency?, digits?)` | 金额格式化（整列固定币种） | `:formatter="appGridFormatter.money()"` |
| `moneyFromRow` | `(getCurrency, digits?)` | 金额格式化（币种由行推导） | `:formatter="appGridFormatter.moneyFromRow((row) => row.currency)"` |

### 文本处理

| 方法 | 参数 | 用途 | 示例 |
|------|------|------|------|
| `prefix` | `(prefix)` | 添加前缀 | `:formatter="appGridFormatter.prefix('¥')"` |
| `suffix` | `(suffix)` | 添加后缀 | `:formatter="appGridFormatter.suffix('%')"` |
| `array` | `(splitter?)` | 数组显示 | `:formatter="appGridFormatter.array(', ')"` |

### 空值处理

| 方法 | 参数 | 用途 | 示例 |
|------|------|------|------|
| `onEmpty` | `(label)` | 空值显示标签 | `:formatter="appGridFormatter.onEmpty('暂无')"` |

---

## 关联对象显示

**规则**：关联对象用 `prop` 路径，无需 formatter

```vue
<!-- ✅ 正确：prop 路径 -->
<el-table-column label="客户" prop="customer.shortName"/>

<!-- ❌ 错误：手写 formatter -->
<el-table-column label="客户" :formatter="row => row.customer?.shortName || ''"/>
```

---

## 空值处理规则

**核心原则**：不要人为增加不必要的 `-` 占位符

| 场景 | 做法 | 说明 |
|------|------|------|
| 默认情况 | 空就空着，不加占位符 | AppGridFormatter 内部会处理空值显示 |
| 需求明确要求 | `appGridFormatter.onEmpty('暂无')` 或 `dict(..., '未设置')` | 第二参数仅在需求明确要求时使用 |
| **禁止做法** | `|| '-'` 或 `?? '-'` 批量加 `-` 占位符 | 不要在模板中手动添加 `-` |

**说明**：
- AppGridFormatter 内部对空值有默认处理逻辑（如返回 `-` 或空白）
- 这是框架内部的实现，**开发时不需要关心**
- **重要的是**：不要在业务代码中手动添加 `|| '-'` 或 `?? '-'` 这样的占位符
- 如果业务需求明确要求空值显示特定文案（如"暂无"、"未设置"），使用 `onEmpty()` 或 `dict()` 的第二参数

---

## 常见错误对比

| ❌ 错误做法 | ✅ 正确做法 |
|-----------|-----------|
| 手写 `:formatter="row => row.status === 'DRAFT' ? '草稿' : '已生效'"` | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` |
| 金额列无格式化 | `:formatter="appGridFormatter.money()"` |
| 日期列手写格式化 | `:formatter="appGridFormatter.date()"` |
| 魔法字符串比较状态 | `XxxService.canEdit(row)` 或 `row.$action?.edit` |
| 批量加 `-` 占位符 | 空就空着 |

---

## 典型代码

```vue
<el-table :data="grid.rows">
  <!-- 状态/字典 -->
  <el-table-column label="状态" :formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"/>
  
  <!-- 金额 -->
  <el-table-column label="金额" prop="amount" :formatter="appGridFormatter.money()"/>
  
  <!-- 动态币种金额 -->
  <el-table-column label="金额" :formatter="appGridFormatter.moneyFromRow((row) => row.currency)"/>
  
  <!-- 日期 -->
  <el-table-column label="签订日期" prop="signingDate" :formatter="appGridFormatter.date()"/>
  
  <!-- 相对时间 -->
  <el-table-column label="更新时间" :formatter="appGridFormatter.timeAge()"/>
  
  <!-- 布尔值 -->
  <el-table-column label="是否审核" :formatter="appGridFormatter.yesOrNo()"/>
  <el-table-column label="审核状态" :formatter="appGridFormatter.onTrue('已审核', 'success')"/>
  
  <!-- 链接 -->
  <el-table-column label="编号" :formatter="appGridFormatter.link(handleOpen)"/>
  
  <!-- 关联对象 -->
  <el-table-column label="客户" prop="customer.shortName"/>
  
<!-- 数字 -->
   <el-table-column label="数量" :formatter="appGridFormatter.number(2)"/>
   
   <!-- 百分比 -->
   <el-table-column label="税率" :formatter="appGridFormatter.percent()"/>
   
   <!-- 前后缀 -->
   <el-table-column label="税率" :formatter="appGridFormatter.suffix('%')"/>
  
  <!-- 数组 -->
  <el-table-column label="标签" :formatter="appGridFormatter.array(', ')"/>
</el-table>
```

---

## 参考

- `framework/component/AppGridFormatter.tsx`
- `references/framework-tools.md`