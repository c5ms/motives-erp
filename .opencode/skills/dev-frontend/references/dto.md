# DTO 定义规范

> **应用场景**：定义前端 DTO 接口类型

---

## 核心规则

- 一个聚合根一个 DTO 文件
- 全部字段可选（`?`）
- 外键与嵌套对象成对：`xxxId` + `xxx?`
- `$action` 字段使用简单 boolean 类型

---

## 1. 基本 DTO 结构

**正确写法**：

```typescript
import type { SupplierDto } from '@/application/model/dto/SupplierDto'
import type { CustomerDto } from '@/application/model/dto/CustomerDto'
import type { MaterialPurchaseContractEntryDto } from '@/application/model/dto/MaterialPurchaseContractEntryDto'

export interface MaterialPurchaseContractDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  $action?: {
    edit?: boolean;
    submit?: boolean;
    delete?: boolean;
    review?: boolean;
    revoke?: boolean;
  };
  no?: string;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  status?: string;
  totalAmount?: number;
  entries?: Array<MaterialPurchaseContractEntryDto>;
}
```

---

## 2. $action 字段规范

**核心规则**：

- `$action` 字段名固定（与后端 `@JsonProperty(value = "$action")` 对应）
- 每个操作是简单 `boolean` 类型，**不是对象**
- 字段名与后端 Action 类字段名一致（camelCase）

**正确写法**：

```typescript
$action?: {
  edit?: boolean;        // ✅ 简单 boolean
  submit?: boolean;
  delete?: boolean;
  revoke?: boolean;
};
```

**错误写法**：

```typescript
// ❌ 多了一层嵌套，与后端序列化不符
export interface XxxAction {
  edit?: { allow: boolean; denyReason?: string };
  submit?: { allow: boolean; denyReason?: string };
}

$action?: XxxAction;
```

**原因**：后端 `Allow.java` 有 `@JsonValue` 注解，序列化时只输出 boolean：

```java
@Data
public class Allow {
    @JsonValue              // 关键：只序列化这个字段
    private boolean allow = true;
    private String denyReason;  // 不序列化到前端
}
```

---

## 3. 外键与嵌套对象

**成对出现**：

```typescript
// ✅ 外键 + 嵌套对象成对
supplierId?: number;
supplier?: Partial<SupplierDto>;

customerId?: number;
customer?: Partial<CustomerDto>;
```

**使用 `Partial<T>`**：

- 嵌套对象使用 `Partial<XxxDto>`，表示只包含部分字段
- 后端通常返回 VO（id、code、name、shortName），不是完整 DTO

---

## 4. 枚举字段

**使用字符串类型**：

```typescript
status?: string;            // 后端枚举序列化为字符串
testType?: string;          // MaterialTestType 枚举
testCategory?: string;      // MaterialTestCategory 枚举
```

**前端有对应枚举字典**：

```typescript
import MaterialTestType from '@/application/model/enums/MaterialTestType'
import SysDictionary from '@/application/dictionary/SysDictionary'

// 使用字典显示
:formatter="appGridFormatter.dict(SysDictionary.MaterialTestType)"

// 使用枚举判断
if (row.testType === MaterialTestType.GARMENT.name) { ... }
```

---

## 5. 子列表

**数组类型**：

```typescript
entries?: Array<MaterialPurchaseContractEntryDto>;
items?: Array<BulkOrderItemDto>;
fees?: Array<DeliveryBookingFeeDto>;
```

---

## 6. 完整示例

```typescript
import type { ThirdCompanyDto } from '@/application/model/dto/ThirdCompanyDto'
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto'
import type { MaterialDto } from '@/application/model/dto/MaterialDto'
import type { CustomerDto } from '@/application/model/dto/CustomerDto'

export interface MaterialTestRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  $action?: {
    edit?: boolean;
    delete?: boolean;
    submit?: boolean;
    start?: boolean;
    complete?: boolean;
    settle?: boolean;
    revoke?: boolean;
  };
  no?: string;
  testType?: string;
  testCategory?: string;
  testNature?: string;
  testItem?: string;
  isUrgent?: boolean;
  feeBearer?: string;
  testOrgId?: number;
  testOrg?: Partial<ThirdCompanyDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  materialId?: number;
  material?: Partial<MaterialDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  reportNo?: string;
  reportDate?: string;
  settlementAmount?: number;
  isSettled?: boolean;
  status?: string;
  remark?: string;
}
```

---

## 常见错误

| 错误 | 正确 |
|------|------|
| `$action?: { edit?: { allow: boolean } }` | `$action?: { edit?: boolean }` |
| 定义单独的 `XxxAction` 接口 | 直接内联在 DTO 中 |
| `supplier?: SupplierDto` | `supplier?: Partial<SupplierDto>` |
| `status?: MaterialTestRequestStatus` | `status?: string` |

---

## 文件位置

```
motives-erp-ui/src/application/model/dto/XxxDto.ts
```

一个聚合根一个文件，不拆分。