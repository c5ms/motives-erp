# ShipmentOrder Action 权限机制完整整改计划

## 问题分析

当前 ShipmentOrderEdit.vue 在前端硬编码权限判断（第163-170行）：

```typescript
const canEdit = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name);
const canDelete = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name);
const canSubmit = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name);
const canEditEstimatedGoods = computed(() => detail.data?.status === ShipmentOrderStatus.DRAFT.name || detail.data?.status === ShipmentOrderStatus.BOOKING.name);
const canEditActualGoods = computed(() => detail.data?.status === ShipmentOrderStatus.BOOKED.name);
const canMarkBooked = computed(() => detail.data?.status === ShipmentOrderStatus.BOOKING.name);
const canMarkShipped = computed(() => detail.data?.status === ShipmentOrderStatus.BOOKED.name);
const canRevoke = computed(() => detail.data?.status === ShipmentOrderStatus.BOOKING.name || detail.data?.status === ShipmentOrderStatus.BOOKED.name || detail.data?.status === ShipmentOrderStatus.SHIPPED.name);
```

后端已有完整的 Action 权限机制（ShipmentOrderAction + ShipmentOrderActionChecker），但：
1. ShipmentOrderAction 只有 edit/submit/delete/revoke 四个字段，缺少 goods 相关权限
2. ShipmentOrderDto 没有 action 字段
3. ShipmentOrderConverter 没有注入 ActionManager

---

## 修改计划

### 步骤 1: 扩展 ShipmentOrderAction.java

**文件**: `d:\codes\motives-erp\motives-erp-service\src\main\java\com\motiveschina\erp\application\actions\ShipmentOrderAction.java`

添加 4 个权限字段：
```java
private Allow editEstimatedGoods = Allow.deny();  // 编辑预计数量（货物明细）
private Allow editActualGoods = Allow.deny();     // 编辑实际数量（货物明细）
private Allow markBooked = Allow.deny();          // 安排进舱
private Allow markShipped = Allow.deny();         // 标记已发货
```

完整后共 8 个权限：edit, submit, delete, revoke, editEstimatedGoods, editActualGoods, markBooked, markShipped

---

### 步骤 2: 扩展 ShipmentOrderActionChecker.java

**文件**: `d:\codes\motives-erp\motives-erp-service\src\main\java\com\motiveschina\erp\application\actions\ShipmentOrderActionChecker.java`

添加对应权限判断逻辑：
```java
boolean isDraft = status == ShipmentOrderStatus.DRAFT;
boolean isBooking = status == ShipmentOrderStatus.BOOKING;
boolean isBooked = status == ShipmentOrderStatus.BOOKED;
boolean canRevoke = isBooking || isBooked || status == ShipmentOrderStatus.SHIPPED;

return new ShipmentOrderAction()
    .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
    .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
    .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
    .setRevoke(Allow.allowWhen(canRevoke, "只有待订舱、已订舱、已发货状态可撤销"))
    .setEditEstimatedGoods(Allow.allowWhen(isDraft || isBooking, "只有草稿和待订舱状态可编辑预计数量"))
    .setEditActualGoods(Allow.allowWhen(isBooked, "只有已订舱状态可编辑实际数量"))
    .setMarkBooked(Allow.allowWhen(isBooking, "只有待订舱状态可安排进舱"))
    .setMarkShipped(Allow.allowWhen(isBooked, "只有已订舱状态可标记发货"));
```

---

### 步骤 3: ShipmentOrderDto.java 添加 action 字段

**文件**: `d:\codes\motives-erp\motives-erp-service\src\main\java\com\motiveschina\erp\application\model\dto\ShipmentOrderDto.java`

```java
import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;

// 在其他字段之后添加：
@JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
@Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
private ShipmentOrderAction action;
```

---

### 步骤 4: ShipmentOrderConverter.java 注入 ActionManager

**文件**: `d:\codes\motives-erp\motives-erp-service\src\main\java\com\motiveschina\erp\application\converter\ShipmentOrderConverter.java`

修改：
```java
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.framework.core.action.ActionManager;

@Component
@RequiredArgsConstructor
public class ShipmentOrderConverter {
    private final ModelMapper modelMapper;
    private final ActionManager actionManager;  // 新增
    // ...

    public ShipmentOrderDto toQueryResult(ShipmentOrder entity) {
        // ... 现有逻辑
        dto.setAction(actionManager.getPermission(entity, ShipmentOrderAction.class));  // 新增
        return dto;
    }

    public ShipmentOrderDto toDto(ShipmentOrder booking) {
        // ... 现有逻辑
        dto.setAction(actionManager.getPermission(booking, ShipmentOrderAction.class));  // 新增
        return dto;
    }
}
```

需要删除 `@RequiredArgsConstructor` 当前依赖的旧字段（shipmentOrderRepository/materialExportRepository）检查是否仍在使用。如果不使用，一并删除。

---

### 步骤 5: 前端 ShipmentOrderDto.ts 扩展 $action

**文件**: `d:\codes\motives-erp\motives-erp-ui\src\application\model\dto\ShipmentOrderDto.ts`

```typescript
$action?: {
  edit?: boolean;
  submit?: boolean;
  delete?: boolean;
  revoke?: boolean;
  editEstimatedGoods?: boolean;
  editActualGoods?: boolean;
  markBooked?: boolean;
  markShipped?: boolean;
};
```

---

### 步骤 6: ShipmentOrderEdit.vue 使用 $action 替代硬编码

**文件**: `d:\codes\motives-erp\motives-erp-ui\src\application\view\domain\delivery\ShipmentOrderEdit.vue`

删除第163-170行的全部 computed，替换为：
```typescript
const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canSubmit = computed(() => !!detail.data?.$action?.submit);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canEditEstimatedGoods = computed(() => !!detail.data?.$action?.editEstimatedGoods);
const canEditActualGoods = computed(() => !!detail.data?.$action?.editActualGoods);
const canMarkBooked = computed(() => !!detail.data?.$action?.markBooked);
const canMarkShipped = computed(() => !!detail.data?.$action?.markShipped);
```

现在可以安全删除 `ShipmentOrderStatus` 的导入（如果其他地方没有使用）。

---

## 涉及文件清单

| 文件 | 修改类型 |
|------|----------|
| `ShipmentOrderAction.java` | 扩展 4 个权限字段 |
| `ShipmentOrderActionChecker.java` | 扩展权限判断逻辑 |
| `ShipmentOrderDto.java` | 添加 action 字段 |
| `ShipmentOrderConverter.java` | 注入 ActionManager，设置 action |
| `ShipmentOrderDto.ts` | 扩展 $action 类型定义 |
| `ShipmentOrderEdit.vue` | 替换全部权限判断为 $action |

## 预期效果

- 所有权限判断逻辑集中在后端 ShipmentOrderActionChecker
- 前端不再硬编码状态判断，只读取后端返回的 `$action`
- 权限逻辑统一、可维护