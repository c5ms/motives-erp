# 注释规范

> **应用场景**：类、方法、代码块的注释编写

***

## 核心原则

| 原则       | 说明                |
| -------- | ----------------- |
| **注释目的** | 解释"为什么"而非"做什么"    |
| **内容优先** | 有价值就写，没价值不写，不硬套格式 |
| **避免冗余** | 不翻译代码、不注释显而易见的逻辑  |

***

## 锚点机制（第一优先级）

> **目的**：让AI快速定位业务规则和计算公式，便于代码理解和维护。

### 格式

| 锚点 | 格式              | 用途   |
| -- | --------------- | ---- |
| 公式 | `// 公式：xxx=xxx` | 计算公式 |
| 规则 | `// 规则：xxx`     | 业务规则 |

> **重要**：锚点必须使用单行 `//` 形式，不混合到 `/** */` 中。

### 使用时机

| 场景        | 是否需要 | 原因     |
| --------- | ---- | ------ |
| 有计算公式需要注释 | ✅    | 帮助AI定位 |
| 有业务规则需要注释 | ✅    | 帮助AI定位 |
| 代码本身已清晰   | ❌    | 不要生搬硬套 |

### 示例对比

**正确**：

```java
// 公式：订单总数量 = Σ(item.totalQuantity)
public void tidy() {
    this.totalOrderQuantity = items.stream()
        .map(BulkOrderItem::getTotalQuantity)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
}

// 规则：订单提交需报价单已生效
public void submit() {
    AssertionUtils.must(quotation.getStatus() == EFFECTIVE, "报价单必须已生效");
}
```

**错误**（生搬硬套）：

```java
// 公式：返回ID（无意义，代码本身已清晰）
public Long getId() { return id; }

// 规则：设置状态（无意义，代码翻译）
public void setStatus(Status status) { this.status = status; }

/** 规则：仅草稿可提交 */  // 错误：锚点混用到 /** */ 中
public void submit() { }
```

***

## 分层规则

### 类注释

**格式**：`/** 名称 + 定位 */`

**定位类型**：

| 层级         | 定位描述    |
| ---------- | ------- |
| Domain     | 领域层核心实体 |
| Service    | 应用层业务用例 |
| Manager    | 跨模块协调层  |
| Converter  | 数据转换层   |
| Controller | REST入口层 |
| Repository | 数据访问层   |
| Infra      | 应用层基础设施 |

**示例**：

```java
/**
 * 付款管理器
 * 定位：跨模块协调层
 */
public class PaymentManager { }
```

***

### 方法注释

**格式**：

- 锚点注释：`// 规则：xxx` 或 `// 公式：xxx=xxx`（单独一行）
- 普通说明：`/** 内容 */`

**何时需要**：

| 场景            | 是否需要 | 写什么             |
| ------------- | ---- | --------------- |
| 有业务规则约束       | ✅    | `// 规则：xxx`     |
| 有计算公式         | ✅    | `// 公式：xxx=xxx` |
| 有非直观逻辑        | ✅    | `/** 原因说明 */`   |
| 有跨模块调用链路      | ✅    | `/** 调用链路 */`   |
| 简单CRUD/方法名已清晰 | ❌    | -               |

**示例**：

```java
// 规则：仅草稿可提交
public void submit() { }

// 公式：付款金额 = 结算金额 − 预付款抵扣
// 预付款不参与计算，净金额不能为负
public void recalculatePaymentAmount() { }

/**
 * 发票匹配生效 → syncInvoiceSurplus → InvoiceMatchRequestService
 */
public void onInvoiceMatched() { }
```

***

### 方法体步骤标注

**格式**：`// 步骤N：动词 + 对象`

**何时需要**：有多个逻辑步骤时标注，简单赋值/返回不需要。

**步骤动词**：查询、校验、计算、更新、触发、同步、生成

**示例**：

```java
public void submitContract(MaterialPurchaseContract contract) {
    // 步骤1：校验状态
    AssertionUtils.must(contract.getStatus() == DRAFT, "只有草稿可提交");
    
    // 步骤2：更新状态
    contract.submit();
    
    // 步骤3：同步关联数据
    syncContractSchedules(contract);
    
    // 步骤4：生成文件
    generateContractFileIfPossible(contract);
}
```

***

### 字段注释

**格式**：`// [来源] [用途/规则]`

**来源类型**：

| 来源    | 说明       | 示例                     |
| ----- | -------- | ---------------------- |
| 用户输入  | 用户直接输入   | `// 用户输入 必填`           |
| 上游实体  | 从关联实体继承  | `// 从bulkOrder继承 限定范围` |
| 计算字段  | 由其他字段计算  | `// 计算 汇总子明细数量`        |
| 状态机控制 | 只能通过方法修改 | `// 状态机控制 只能通过方法修改`    |
| 系统生成  | 自动生成     | `// 系统生成 创建时间`         |

**示例**：

```java
// 用户输入 查询条件 唯一
@Column(name = "code", length = 64, unique = true)
private String code;

// 状态机控制 只能通过方法修改
@Enumerated(EnumType.STRING)
@Column(name = "status", length = 32, nullable = false)
private CustomerStatus status = CustomerStatus.DRAFT;
```

***

## 禁止项

| 禁止项                          | 反例                     | 原因          |
| ---------------------------- | ---------------------- | ----------- |
| `@author`/`@date`/`@version` | `@author 张三`           | Git已记录      |
| `// TODO:`                   | `// TODO: 优化性能`        | 用Issue跟踪    |
| 代码翻译                         | `// 设置状态为FULL`         | 显而易见        |
| 空洞标签                         | `/** 职责：xxx */`（无实际内容） | 格式主义        |
| 无意义锚点                        | `// 公式：返回ID`           | 生搬硬套        |
| 锚点混用                         | `/** 规则：xxx */`        | 必须用 `//` 形式 |

***

## 检查清单

**写完代码后逐项检查**：

| 检查项     | 检查内容                        |
| ------- | --------------------------- |
| **锚点**  | 有业务规则是否标记 `// 规则：xxx`？      |
| <br />  | 有计算公式是否标记 `// 公式：xxx=xxx`？  |
| <br />  | 锚点是否使用单行 `//` 形式？           |
| <br />  | 锚点是否只在需要注释时才写？              |
| **类**   | 是否有定位？                      |
| **方法**  | 是否有业务规则/非直观逻辑/调用链路？有则写，无则不写 |
| **方法体** | 有多个逻辑步骤是否有步骤标注？             |
| **字段**  | 是否有来源说明？                    |
| **通用**  | 是否解释"为什么"而非"做什么"？           |
| <br />  | 是否删除了代码翻译/显而易见/空洞标签/无意义锚点？  |

