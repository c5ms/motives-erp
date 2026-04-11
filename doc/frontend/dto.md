# DTO 定义规范

> **应用场景**：定义前端 DTO 接口类型

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 一个聚合根一个 DTO 文件 | 放在 `application/model/dto/XxxDto.ts` |
| 全部字段可选 | 使用 `?` |
| 外键与嵌套成对 | `xxxId?: number` + `xxx?: Partial<XxxDto>` |
| 禁止创建独立 Vo 文件 | 前端不需要 `XxxVo.ts`，用 `Partial<XxxDto>` |
| `$action` 字段名固定 | 与后端 `@JsonProperty(value = "$action")` 对应 |
| `$action` 是简单 boolean | 不是 `{ allow: boolean }` 对象 |

---

## $action 字段规范

```typescript
// ✅ 正确写法
$action?: {
  edit?: boolean;        // 简单 boolean
  submit?: boolean;
  delete?: boolean;
  revoke?: boolean;
};

// ❌ 错误写法
$action?: {
  edit?: { allow: boolean; denyReason?: string };  // 多了一层嵌套
};
```

**原因**：后端 `Allow.java` 有 `@JsonValue` 注解，序列化时只输出 boolean。

---

## 外键与嵌套规范

```typescript
// ✅ 成对出现
supplierId?: number;
supplier?: Partial<SupplierDto>;

customerId?: number;
customer?: Partial<CustomerDto>;
```

---

## 枚举字段

使用字符串类型：

```typescript
status?: string;            // 后端枚举序列化为字符串
testType?: string;          // MaterialTestType 枚举
```

---

## 子列表

```typescript
entries?: Array<MaterialPurchaseContractEntryDto>;
items?: Array<BulkOrderItemDto>;
```

---

## 常见错误

| 错误 | 正确 |
|------|------|
| `$action?: { edit?: { allow: boolean } }` | `$action?: { edit?: boolean }` |
| `supplier?: SupplierDto` | `supplier?: Partial<SupplierDto>` |
| `status?: MaterialTestRequestStatus` | `status?: string` |