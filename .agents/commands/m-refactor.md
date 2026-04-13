---
description: 技术代码重构（命名、职责、坏味道、分层约束、接口设计）。用法：/m-refactor <文件路径>
---

参考《软件设计哲学》和《重构》的哲学思想，分析并且重构 $1

## 评审清单

1. 类命名合理吗？（业务语义 vs 技术语义）
2. 类职责单一吗？（是否混杂其他层职责）
3. 类分层定位合理吗？（是否违反 AGENTS.md 分层约束）
4. 方法命名合理吗？（业务语义 vs 技术语义）
5. 方法职责单一吗？（一个方法是否做多件事）
6. 方法实现逻辑清晰吗？（关键步骤注释、业务规则说明）
7. 接口设计合理吗？（类型安全、泛型约束、语义对称）
8. 类型安全检查？（魔法值、instanceof、字符串匹配）
9. 异常处理合理吗？（吞异常 vs 抛异常、重复 try-catch）
10. 核心业务场景描述清楚吗？（业务意图、核心规则）

---

## 哲学指导

- 《软件设计哲学》："深模块"——接口简单，实现可复杂
- 《重构》："内联"消除无意义的中间转发
- 《重构》：职责单一原则——判断逻辑归属处理者而非调用者
- 命名一致性：相似职责的方法命名应统一，语义应对称
- **禁止过度封装**：浅接口（只做转发）和简单逻辑应保持内联，而非抽离成私有方法

---

## 阶段一：理解现状

1. 阅读开发规范（避免误判分层职责）：
   - 参考 AGENTS.md 中的开发规范和场景索引
   - 重点：分层架构约束、Entity 禁止事项、Manager 职责边界
2. 绘制上下游调用链：上游调用者 → 当前代码 → 下游被调用者
3. 理解业务场景：这段代码解决什么业务问题？
4. 识别输入输出：参数来源、返回值去向、副作用范围

---

## 阶段二：诊断问题

5. 代码坏味道检查（参考清单）：
   - 泛化命名：`data`, `info`, `result`, `temp`, `flag`
   - 职责混杂：一个方法做N件事
   - 参数过多：>4个参数
   - 重复代码：相似逻辑多处出现
   - 魔法值：字符串常量用于业务判断
   - 空实现：骨架代码无实际逻辑
   - 未使用声明：注解或变量无实际调用

6. 类型安全检查：
   - instanceof 判断是否必要？（泛型接口替代）
   - 字符串匹配是否类型安全？（枚举替代字符串判断）
   - 枚举转换异常处理是否合理？（吞异常留null vs 抛异常阻断）

7. 异常处理检查：
   - try-catch 是否重复出现？（抽取统一方法）
   - catch 后是否仅日志？（异常值保持 null 可能导致后续问题）
   - 是否需要传播异常？（阻断流程 vs 隐式失败）

8. 职责定位分析（必须遵守分层架构约束）：
   - 当前代码是否混杂了本该属于上游的职责？（如参数组装）
   - 当前代码是否混杂了本该属于下游的职责？（如数据格式化）
   - 判断逻辑归属谁？（处理者判断 vs 调用者判断）
   - 能否通过"推向上游/下游"简化当前代码？（但必须遵守分层约束）

---

## 阶段三：接口设计评审

9. 接口参数类型：
   - 是否使用基类参数？
   - 是否可以用泛型约束替代？（编译时类型安全）
   - 运行时类型检查是否可以消除？

10. 方法语义对称性：
    - 相似职责的方法命名是否统一？
    - 参数不同但语义对称的方法是否命名一致？
    - 技术语义 vs 业务语义？（事件风格 vs 处理风格）

11. 判断逻辑归属：
    - 声明式风格 vs 判断式风格？
    - 判断逻辑复杂 → 判断式风格（处理者判断）
    - 判断逻辑简单 → 声明式风格（调用者匹配）
    - 哪种更符合业务语义？

---

## 阶段四：重构方案

12. 命名优化：消除泛化命名，体现业务概念
13. 职责划分：确保方法单一职责，不同方法正交
14. 可见性审查：public/private 是否合理，消除不必要的公开方法，清理死代码
15. 方法签名设计：签名体现问题空间，泛型约束编译时安全
16. 注释策略：遵循分层注释规范，详见下方「注释规范」章节
17. **过度封装检查**：
    - 封装的时机：
      - 逻辑复杂（>10行且有独立业务含义）
      - 多处复用
      - 有独立测试价值
      - 抽离后可读性提升
    - 不封装的时机：
      - 浅接口（只做一行转发，无业务逻辑）
      - 只调用一次
      - 逻辑简单（<10行或无独立含义）
      - 抽离后需跳转才能理解完整流程
    - 错误示例：
      - `submitToDingTalk()` 只调用 `dingClient.startProcessInstance()`，无业务含义
      - `processApprovalResult()` 简单状态判断，留在上下文更易读
    - 正确做法：内联简单逻辑，保持代码在上下文中连续可读

---

## 阶段五：用户决策确认

18. 方案呈现：
    - 每次给出多个方案（推荐方案 + 其他方案）
    - 说明每个方案的优缺点
    - 以表格形式呈现对比

19. 用户选择：
    - 使用 question 工具让用户选择
    - 记录用户选择及理由
    - 记录用户提出的观点

20. 影响评估：
    - 变更影响范围（调用者数量）
    - 回滚成本评估
    - 是否需要调整方案

---

## 阶段六：验证交付

21. 变更提纲：以表格形式呈现修改点
22. 行为等价验证：确认重构前后对外表现一致
23. 编译验证：运行编译命令确认无错误

---

## 绝对约束

- **行为等价**：重构前后的对外表现和最终结果必须 100% 一致
- **不引入新依赖**：只使用当前代码库已有的技术栈和类库
- **禁止过度工程**：如果当前代码已经足够清晰，则保持原样
- **禁止过度封装**：浅接口和简单逻辑保持内联，避免无意义的私有方法拆分
- **增量提交**：每次重构保持小步快跑，可独立回滚
- **用户决策优先**：每次方案变更需用户确认，不擅自决定

---

## 注释规范

基于 `application/manager` 目录的最佳实践，制定以下分层注释规范：

### 一、类级别注释

#### 1.1 基本结构

```java
/**
 * [业务名称][Manager/Calculator/Validator]
 * <p>
 * 负责：[一句话职责描述]
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>[业务概念1] = [计算公式/业务规则]</li>
 *   <li>[业务概念2] = [计算公式/业务规则]</li>
 * </ul>
 *
 * <h3>[业务规则标题]</h3>
 * <ul>
 *   <li>[规则描述1]</li>
 *   <li>[规则描述2]</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>[触发点1] → [方法名] → [调用者]</li>
 *   <li>[触发点2] → [方法名] → [调用者]</li>
 * </ul>
 */
```

#### 1.2 注释要素说明

| 要素 | 必需性 | 说明 | 示例 |
|------|--------|------|------|
| 职责描述 | 必需 | 一句话说明该类解决什么业务问题 | "负责：付款金额计算、付款结算确认" |
| 核心概念 | 推荐 | 列出关键业务概念和计算公式 | "采购付款金额 = 采购结算单合计 − 预付款抵扣合计" |
| 业务规则 | 可选 | 复杂业务规则需单独列出 | "开票金额 ≈ 结算金额（误差≤0.01） → FULL" |
| 触发场景 | 推荐 | 列出主要调用链，便于理解业务流程 | "发票匹配生效 → syncInvoiceSurplus → InvoiceMatchRequestService" |

#### 1.3 最佳实践示例

**示例1：复杂业务逻辑（CustomsManager）**
```java
/**
 * 加贸手册用量计算器
 * <p>
 * 负责：核注清单导入/删除时的手册用量同步
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>料件进口：进口数量 = 现有进口数量 + 申报数量</li>
 *   <li>成品出口：出口数量 + 料件消耗（按单耗计算）</li>
 *   <li>料件出口：消耗数量 = 现有消耗数量 + 申报数量</li>
 * </ul>
 *
 * <h3>三种场景</h3>
 * <ul>
 *   <li>IMPORT + MATERIAL → syncMaterialImportUsage（料件进口）</li>
 *   <li>EXPORT + BULK → syncBulkExportUsage（成品出口）</li>
 *   <li>EXPORT + MATERIAL → syncMaterialExportUsage（料件出口）</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>核注清单导入 → syncXxxUsage(rollback=false) → SasInvtHeadService</li>
 *   <li>核注清单删除 → syncXxxUsage(rollback=true) → SasInvtHeadService</li>
 * </ul>
 */
```

**示例2：简洁职责（ProductionManager）**
```java
/**
 * 生产业务协调器
 * 职责：封装排产生命周期、合同关联、核料流程的核心业务逻辑
 */
```

### 二、方法级别注释

#### 2.1 公开方法注释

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

**示例：**
```java
/**
 * 同步料件进口用量
 * <p>
 * 场景：核注清单为料件进口（IMPORT + MATERIAL）
 * <br>
 * 计算：进口数量 = 现有 + 申报数量（回退时做减法，clamp到0）
 * </p>
 */
public void syncMaterialImportUsage(SasInvtHead head, boolean rollback) {
    // ...
}

/**
 * 重算付款总金额
 * <p>
 * 流程：计算结算单合计 → 计算预付款抵扣 → 计算净金额
 * </p>
 */
public void recalculateTotalAmount(PaymentRequest paymentRequest) {
    // ...
}
```

#### 2.2 私有方法注释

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

**示例：**
```java
/**
 * 增量/回退调整
 * <p>
 * rollback=false → 加法；rollback=true → 减法
 * <br>
 * clampToZero=true → 结果不低于0（用于进口/出口数量）
 * </p>
 */
private BigDecimal adjust(BigDecimal current, BigDecimal delta, boolean rollback, boolean clampToZero) {
    // ...
}

/**
 * 确定发票状态
 * <p>
 * 规则：开票金额与结算金额对比
 * </p>
 */
private MaterialPurchaseReceiptInvoiceStatus determineInvoiceStatus(
        BigDecimal invoicedAmount, BigDecimal settledAmount) {
    // ...
}
```

### 三、代码块注释

#### 3.1 步骤标注

在复杂方法中，用数字标注关键步骤：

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

#### 3.2 业务规则说明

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

### 四、分隔符使用

#### 4.1 方法分组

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

#### 4.2 业务场景分组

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

### 五、注释原则

#### 5.1 写什么

| 类型 | 写什么 | 示例 |
|------|--------|------|
| 业务意图 | 为什么这样做 | "历史上允许出现负数（用于对账回退/补录）" |
| 业务规则 | 关键判断条件 | "开票金额 ≈ 结算金额（误差≤0.01） → FULL" |
| 计算公式 | 业务计算逻辑 | "采购付款金额 = 采购结算单合计 − 预付款抵扣合计" |
| 触发场景 | 调用链路 | "发票匹配生效 → syncInvoiceSurplus → InvoiceMatchRequestService" |
| 业务概念 | 领域知识 | "台账 = 收料明细的结算记录" |

#### 5.2 不写什么

| 类型 | 不写什么 | 反例 | 正确做法 |
|------|----------|------|----------|
| 代码翻译 | 把代码翻译成中文 | "// 设置发票状态为FULL" | 删除此类注释 |
| 显而易见 | 一目了然的逻辑 | "// 遍历列表" | 删除此类注释 |
| 技术细节 | 实现细节 | "// 使用Stream API进行过滤" | 只在必要时说明技术选择原因 |
| TODO | 未完成的工作 | "// TODO: 优化性能" | 使用 TODO 注解或 Issue 跟踪 |

#### 5.3 注释时机

| 场景 | 是否需要注释 | 原因 |
|------|--------------|------|
| 复杂业务逻辑 | ✅ 必需 | 帮助理解业务意图 |
| 非直观的代码 | ✅ 必需 | 解释为什么这样做 |
| 公开API | ✅ 必需 | 便于调用者理解 |
| 业务规则 | ✅ 必需 | 记录业务知识 |
| 简单的CRUD | ❌ 不需要 | 代码本身已足够清晰 |
| 标准模式 | ❌ 不需要 | 如标准的Builder模式、Getter/Setter |
| 自解释代码 | ❌ 不需要 | 命名良好的代码 |

### 六、注释检查清单

重构时，按以下清单检查注释质量：

- [ ] 类注释是否包含职责描述？
- [ ] 类注释是否列出核心概念和计算公式？
- [ ] 类注释是否说明触发场景（调用链）？
- [ ] 公开方法是否说明业务场景和流程？
- [ ] 私有方法是否说明目的和规则？
- [ ] 复杂逻辑是否有步骤标注？
- [ ] 关键业务规则是否有说明？
- [ ] 是否删除了代码翻译类注释？
- [ ] 是否删除了显而易见的注释？
- [ ] 注释是否解释"为什么"而非"做什么"？

```
