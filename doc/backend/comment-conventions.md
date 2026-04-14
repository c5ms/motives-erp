# 注释规范

> **应用场景**：类、方法、代码块的注释编写

---

## 核心原则

| 原则 | 说明 |
|------|------|
| **注释目的** | 解释"为什么"而非"做什么" |
| **注释时机** | 只注释复杂业务逻辑、非直观代码、公开API、业务规则 |
| **避免冗余** | 不翻译代码、不注释显而易见的逻辑 |

---

## 一、类级别注释

### 1.1 基本原则

类注释应简洁明了，只描述业务定位和核心职责范围，不需要具体的功能细节。

### 1.2 基本结构

```java
/**
 * [业务名称]管理器
 * 职责：[一句话描述核心职责范围]
 */
```

> 完整示例见第七节。

---

## 二、方法级别注释

### 2.1 公开方法注释

```java
/**
 * [方法业务名称]
 * <p>
 * 场景：[什么情况下调用此方法]
 * <br>
 * 流程：[关键步骤，用 → 连接]
 * </p>
 */
public void syncMaterialImportUsage(SasInvtHead head, boolean rollback) {
    // ...
}
```

> 完整示例见第七节。

### 2.2 私有方法注释

```java
/**
 * [方法目的]
 * <p>
 * 规则：[关键业务规则]
 * </p>
 */
private BigDecimal adjust(BigDecimal current, BigDecimal delta, boolean rollback, boolean clampToZero) {
    // ...
}
```

> 完整示例见第七节。

---

## 三、代码块注释

### 3.1 步骤标注

在多步骤的方法中，标注关键步骤：

```java
public void recalculateTotalAmount(PaymentRequest paymentRequest) {
    if (paymentRequest.isAdvancePayment()) {
        return;
    }

    BigDecimal gross = BigDecimal.ZERO;

    // 1. 采购结算单金额合计
    gross = gross.add(materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId())
        .stream()
        .map(MaterialPurchaseSettlement::getTotalAmount)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add));

    // 2. 加工结算单金额合计
    gross = gross.add(productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId())
        .stream()
        .map(ProductionSettlement::getTotalAmount)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add));

    // 3. 物流部门费用合计
    // ...

    // 4. 船务结算单金额合计
    // ...

    // 5. 计算预付款抵扣（仅采购/加工）
    BigDecimal offsetSum = calculateAdvanceOffset(paymentRequest);

    // 6. 计算净金额：结算合计 − 预付抵扣
    BigDecimal net = gross.subtract(offsetSum).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    if (net.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalStateException("预付款抵扣金额超过结算金额，净金额为负: " + net);
    }
    paymentRequest.setTotalAmount(net);
}
```

### 3.2 业务规则说明

在关键业务逻辑处，用行内注释说明规则：

```java
// expConsumeQty 历史上允许出现负数（用于对账回退/补录），保持原逻辑不做 clamp
BigDecimal updatedConsume = adjust(dec0(img.getExpConsumeQty()), consumeQty, rollback, false);
```

```java
// 规则：过滤钉钉API返回的字符串"null"（非Java null）
if (formValue != null && !"null".equals(formValue.getValue())) {
    // ...
}
```

```java
// 规则：开票金额 ≈ 结算金额（误差≤0.01） → FULL
if (Math.abs(invoicedAmount.subtract(settledAmount).doubleValue()) <= 0.01) {
    return MaterialPurchaseReceiptInvoiceStatus.FULL;
}
```

---

## 四、分隔符使用

### 4.1 方法分组

使用分隔符对方法进行逻辑分组：

```java
// ==================== 公开方法（对外接口） ====================

public void syncMaterialImportUsage(SasInvtHead head, boolean rollback) {
    // ...
}

public void syncBulkExportUsage(SasInvtHead head, boolean rollback) {
    // ...
}

// ==================== 私有方法（内部实现） ====================

private BigDecimal adjust(BigDecimal current, BigDecimal delta, boolean rollback, boolean clampToZero) {
    // ...
}
```

### 4.2 业务场景分组

```java
// ==================== 排产申请 ====================

public void createScheduleForOrder(BulkOrder order) {
    // ...
}

// ==================== 生产报告 ====================

public void submitProductionReport(ProductionReport report) {
    // ...
}

// ==================== 发货状态 ====================

public void syncDeliveryStatus(DeliveryBooking booking) {
    // ...
}
```

---

## 五、注释原则

### 5.1 写什么

| 类型 | 写什么 | 示例 |
|------|--------|------|
| 业务意图 | 为什么这样做 | "历史上允许出现负数（用于对账回退/补录）" |
| 业务规则 | 关键判断条件 | "开票金额 ≈ 结算金额（误差≤0.01） → FULL" |
| 计算公式 | 业务计算逻辑 | "采购付款金额 = 采购结算单合计 − 预付款抵扣合计" |
| 触发场景 | 调用链路 | "发票匹配生效 → syncInvoiceSurplus → InvoiceMatchRequestService" |
| 业务概念 | 领域知识 | "台账 = 收料明细的结算记录" |

### 5.2 不写什么

| 类型 | 不写什么 | 反例 | 正确做法 |
|------|----------|------|----------|
| 代码翻译 | 把代码翻译成中文 | "// 设置发票状态为FULL" | 删除此类注释 |
| 显而易见 | 一目了然的逻辑 | "// 遍历列表" | 删除此类注释 |
| 技术细节 | 实现细节 | "// 使用Stream API进行过滤" | 只在必要时说明技术选择原因 |
| TODO | 未完成的工作 | "// TODO: 优化性能" | 使用 TODO 注解或 Issue 跟踪 |

### 5.3 注释时机

| 场景 | 是否需要注释 | 原因 |
|------|--------------|------|
| 复杂业务逻辑 | ✅ 必需 | 帮助理解业务意图 |
| 非直观的代码 | ✅ 必需 | 解释为什么这样做 |
| 公开API | ✅ 必需 | 便于调用者理解 |
| 业务规则 | ✅ 必需 | 记录业务知识 |
| 简单的CRUD | ❌ 不需要 | 代码本身已足够清晰 |
| 标准模式 | ❌ 不需要 | 如标准的Builder模式、Getter/Setter |
| 自解释代码 | ❌ 不需要 | 命名良好的代码 |

---

## 六、注释检查清单

重构时，按以下清单检查注释质量：

- [ ] 类注释是否包含职责描述？
- [ ] 公开方法是否说明业务场景和流程？
- [ ] 私有方法是否说明目的和规则？
- [ ] 复杂逻辑是否有步骤标注？
- [ ] 关键业务规则是否有说明？
- [ ] 是否删除了代码翻译类注释？
- [ ] 是否删除了显而易见的注释？
- [ ] 注释是否解释"为什么"而非"做什么"？

---

## 七、完整示例

### 7.1 Manager 类示例

```java
/**
 * 付款管理器
 * 职责：付款金额计算、付款结算确认
 */
@Component
@RequiredArgsConstructor
public class PaymentManager {

    private final MaterialSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;

    // ==================== 公开方法（对外接口） ====================

    /**
     * 重算付款总金额
     * <p>
     * 场景：结算单关联/取消关联、预付款抵扣/取消抵扣
     * <br>
     * 流程：计算结算单合计 → 计算预付款抵扣 → 计算净金额
     * </p>
     */
    public void recalculateTotalAmount(PaymentRequest paymentRequest) {
        if (paymentRequest.isAdvancePayment()) {
            return;
        }

        BigDecimal gross = BigDecimal.ZERO;

        // 1. 采购结算单金额合计
        gross = gross.add(materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId())
            .stream()
            .map(MaterialPurchaseSettlement::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 2. 加工结算单金额合计
        gross = gross.add(productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId())
            .stream()
            .map(ProductionSettlement::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 3. 计算预付款抵扣（仅采购/加工）
        BigDecimal offsetSum = calculateAdvanceOffset(paymentRequest);

        // 4. 计算净金额：结算合计 − 预付抵扣
        BigDecimal net = gross.subtract(offsetSum).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("预付款抵扣金额超过结算金额，净金额为负: " + net);
        }
        paymentRequest.setTotalAmount(net);
    }

    // ==================== 私有方法（内部实现） ====================

    /**
     * 计算预付款抵扣合计
     * <p>
     * 规则：仅采购/加工结算单参与抵扣
     * </p>
     */
    private BigDecimal calculateAdvanceOffset(PaymentRequest paymentRequest) {
        // 实现略
        return BigDecimal.ZERO;
    }
}
```

### 7.2 Service 类示例

```java
/**
 * 付款申请服务
 * 职责：付款申请的CRUD、状态流转、权限校验
 */
@Service
@RequiredArgsConstructor
public class PaymentRequestService {

    private final PaymentRequestRepository repository;
    private final PaymentRequestConverter converter;
    private final PaymentManager paymentManager;

    /**
     * 提交付款申请
     * <p>
     * 场景：用户点击"提交"按钮
     * <br>
     * 流程：权限校验 → 状态校验 → 更新状态 → 触发审批流程
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public PaymentRequestDto submit(Long id) {
        var entity = repository.require(id);
        
        // 权限校验
        var permission = actionManager.getPermission(entity, PaymentRequestAction.class);
        permission.getSubmit().mustAllow();
        
        // 状态校验
        AssertionUtils.must(entity.getStatus() == PaymentRequestStatus.DRAFT, "只有草稿状态可以提交");
        
        // 更新状态
        entity.setStatus(PaymentRequestStatus.SUBMITTED);
        
        return converter.toDto(repository.save(entity));
    }
}
```
