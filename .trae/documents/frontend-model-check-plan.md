# 前端Model层字段检查和修正计划

## 📊 任务概览

**目标**：检查前端model层的query、command、dto文件是否与后端字段对应，并修正不一致的地方

**检查范围**：
- command/: 39个文件
- dto/: 150+个文件
- query/: 65个文件
- enums/: 100+个文件（暂不检查，枚举相对稳定）

## 📖 前端Model层设计规范

### DTO定义规范

**核心规则**：
1. 全部字段可选（使用`?`）
2. 外键与嵌套成对：`xxxId?: number` + `xxx?: Partial<XxxDto>`
3. 禁止创建独立Vo文件，使用`Partial<XxxDto>`
4. `$action`字段名固定，是简单boolean
5. 枚举字段使用字符串类型

**正确示例**：
```typescript
export interface SampleOrderDto {
  id?: number;
  no?: string;
  status?: string;  // 枚举用字符串
  supplierId?: number;
  supplier?: Partial<SupplierDto>;  // 外键与嵌套成对
  items?: Array<SampleOrderItemDto>;  // 子列表
  $action?: {
    edit?: boolean;  // 简单boolean
    submit?: boolean;
    delete?: boolean;
  };
}
```

**常见错误**：
```typescript
// ❌ 错误：外键没有嵌套对象
supplierId?: number;

// ❌ 错误：嵌套对象不是Partial
supplier?: SupplierDto;

// ❌ 错误：$action嵌套层级错误
$action?: {
  edit?: { allow: boolean };
};

// ❌ 错误：枚举使用了枚举类型
status?: SampleOrderStatus;
```

---

## 🔍 检查方法

### 检查步骤

1. **读取前端文件**：读取前端的DTO/Query/Command文件
2. **读取后端文件**：读取对应的后端Java文件
3. **对比字段**：
   - 字段名是否一致
   - 字段类型是否匹配
   - 外键与嵌套是否成对
   - 是否有缺失或多余的字段
4. **记录差异**：将差异记录到检查报告中
5. **修正文件**：根据后端定义修正前端文件

### 类型映射规则

| 后端类型 | 前端类型 | 说明 |
|---------|---------|------|
| Long | number | 整数 |
| Integer | number | 整数 |
| BigDecimal | number | 小数 |
| String | string | 字符串 |
| Boolean | boolean | 布尔 |
| LocalDate | string | 日期（YYYY-MM-DD） |
| LocalDateTime | string | 日期时间（ISO格式） |
| Enum | string | 枚举序列化为字符串 |
| List<XxxDto> | Array<XxxDto> | 数组 |
| XxxDto | Partial<XxxDto> | 嵌套对象 |

---

## 📋 检查清单

### 阶段1：高频使用的核心DTO（优先检查）

**影响范围**：核心业务流程，使用频率高

| 序号 | 前端文件 | 后端文件 | 优先级 | 状态 |
|------|---------|---------|--------|------|
| 1 | dto/BulkOrderDto.ts | dto/BulkOrderDto.java | P0 | ⏳ 待检查 |
| 2 | dto/PurchaseOrderDto.ts | dto/PurchaseOrderDto.java | P0 | ⏳ 待检查 |
| 3 | dto/SampleOrderDto.ts | dto/SampleOrderDto.java | P0 | ⏳ 待检查 |
| 4 | dto/MaterialDto.ts | dto/MaterialDto.java | P0 | ⏳ 待检查 |
| 5 | dto/SupplierDto.ts | dto/SupplierDto.java | P0 | ⏳ 待检查 |
| 6 | dto/CustomerDto.ts | dto/CustomerDto.java | P0 | ⏳ 待检查 |
| 7 | dto/FactoryDto.ts | dto/FactoryDto.java | P0 | ⏳ 待检查 |
| 8 | dto/StyleDto.ts | dto/StyleDto.java | P0 | ⏳ 待检查 |
| 9 | dto/DeliveryBookingDto.ts | dto/DeliveryBookingDto.java | P0 | ⏳ 待检查 |
| 10 | dto/InvoiceDto.ts | dto/InvoiceDto.java | P0 | ⏳ 待检查 |

---

### 阶段2：业务单据DTO

**影响范围**：业务单据详情页、编辑页

| 序号 | 前端文件 | 后端文件 | 优先级 | 状态 |
|------|---------|---------|--------|------|
| 11 | dto/ProductionContractDto.ts | dto/ProductionContractDto.java | P1 | ⏳ 待检查 |
| 12 | dto/PurchaseRequestDto.ts | dto/PurchaseRequestDto.java | P1 | ⏳ 待检查 |
| 13 | dto/MaterialRequestDto.ts | dto/MaterialRequestDto.java | P1 | ⏳ 待检查 |
| 14 | dto/ProductionScheduleDto.ts | dto/ProductionScheduleDto.java | P1 | ⏳ 待检查 |
| 15 | dto/BulkShipmentDto.ts | dto/BulkShipmentDto.java | P1 | ⏳ 待检查 |
| 16 | dto/PurchaseSettlementDto.ts | dto/PurchaseSettlementDto.java | P1 | ⏳ 待检查 |
| 17 | dto/ProductionSettlementDto.ts | dto/ProductionSettlementDto.java | P1 | ⏳ 待检查 |
| 18 | dto/DeliveryRequestDto.ts | dto/DeliveryRequestDto.java | P1 | ⏳ 待检查 |
| 19 | dto/PaymentRequestDto.ts | dto/PaymentRequestDto.java | P1 | ⏳ 待检查 |
| 20 | dto/MaterialReceiptDto.ts | dto/MaterialReceiptDto.java | P1 | ⏳ 待检查 |

---

### 阶段3：查询对象Query

**影响范围**：列表页查询条件

| 序号 | 前端文件 | 后端文件 | 优先级 | 状态 |
|------|---------|---------|--------|------|
| 21 | query/BulkOrderQuery.ts | query/BulkOrderQuery.java | P1 | ⏳ 待检查 |
| 22 | query/PurchaseOrderQuery.ts | query/PurchaseOrderQuery.java | P1 | ⏳ 待检查 |
| 23 | query/SampleOrderQuery.ts | query/SampleOrderQuery.java | P1 | ⏳ 待检查 |
| 24 | query/MaterialQuery.ts | query/MaterialQuery.java | P1 | ⏳ 待检查 |
| 25 | query/SupplierQuery.ts | query/SupplierQuery.java | P1 | ⏳ 待检查 |
| 26 | query/CustomerQuery.ts | query/CustomerQuery.java | P1 | ⏳ 待检查 |
| 27 | query/FactoryQuery.ts | query/FactoryQuery.java | P1 | ⏳ 待检查 |
| 28 | query/StyleQuery.ts | query/StyleQuery.java | P1 | ⏳ 待检查 |
| 29 | query/DeliveryBookingQuery.ts | query/DeliveryBookingQuery.java | P1 | ⏳ 待检查 |
| 30 | query/InvoiceQuery.ts | query/InvoiceQuery.java | P1 | ⏳ 待检查 |

---

### 阶段4：命令对象Command

**影响范围**：保存、更新操作

| 序号 | 前端文件 | 后端文件 | 优先级 | 状态 |
|------|---------|---------|--------|------|
| 31 | command/BulkOrderSaveCommand.ts | command/BulkOrderSaveCommand.java | P1 | ⏳ 待检查 |
| 32 | command/PurchaseOrderUpdateClauseCommand.ts | command/PurchaseOrderUpdateClauseCommand.java | P1 | ⏳ 待检查 |
| 33 | command/DeliveryBookingCreateCommand.ts | command/DeliveryBookingCreateCommand.java | P1 | ⏳ 待检查 |
| 34 | command/MaterialBatchAddCommand.ts | command/MaterialBatchAddCommand.java | P1 | ⏳ 待检查 |
| 35 | command/MaterialReceiptSaveCommand.ts | command/MaterialReceiptSaveCommand.java | P1 | ⏳ 待检查 |

---

### 阶段5：其他DTO（按需检查）

**影响范围**：辅助功能、报表等

| 序号 | 前端文件 | 后端文件 | 优先级 | 状态 |
|------|---------|---------|--------|------|
| 36-150 | dto/*.ts | dto/*.java | P2 | ⏳ 待检查 |

---

## 🛠️ 执行计划

### 准备阶段

1. ✅ 阅读前端开发规范，理解前端model层设计方法
2. ✅ 列出所有前端model下的文件清单
3. ⏳ 制定详细的检查和修正计划

### 执行阶段

**第1批（P0核心DTO，10个文件）**：
- 预计时间：2-3小时
- 检查频率最高的核心DTO
- 修正字段不一致的问题
- 验证修改后的功能

**第2批（P1业务单据DTO，10个文件）**：
- 预计时间：2-3小时
- 检查业务单据DTO
- 修正字段不一致的问题

**第3批（P1查询对象Query，10个文件）**：
- 预计时间：1-2小时
- 检查查询对象
- 修正字段不一致的问题

**第4批（P1命令对象Command，5个文件）**：
- 预计时间：1小时
- 检查命令对象
- 修正字段不一致的问题

**第5批（P2其他DTO，按需检查）**：
- 预计时间：根据需要
- 根据实际使用情况选择性检查

---

## 📝 检查报告模板

### 文件检查报告

**文件名**：`BulkOrderDto.ts`

**后端对应文件**：`BulkOrderDto.java`

**检查结果**：
- ✅ 字段名一致
- ❌ 字段类型不一致：`quantity` 后端是`Integer`，前端是`number`
- ❌ 缺失字段：后端有`productionScheduleId`，前端缺失
- ❌ 外键未成对：有`supplierId`，但没有`supplier?: Partial<SupplierDto>`

**修正方案**：
1. 添加缺失字段：`productionScheduleId?: number;`
2. 添加嵌套对象：`supplier?: Partial<SupplierDto>;`
3. 类型保持一致：`quantity?: number;`（正确）

---

## ⚠️ 注意事项

1. **不要破坏现有功能**：修改前先确认字段是否被使用
2. **保持向后兼容**：新增字段使用可选（`?`）
3. **测试验证**：修改后需要测试相关功能
4. **分批执行**：不要一次性修改太多文件
5. **记录变更**：详细记录每次修改的内容

---

## ✅ 验收标准

1. 所有检查的文件都有检查报告
2. 所有字段名与后端一致
3. 所有字段类型与后端匹配
4. 所有外键与嵌套成对出现
5. 前端类型检查通过
6. 功能测试通过

---

**计划创建时间**：2026-05-02  
**预计完成时间**：2026-05-05  
**负责人**：开发团队
