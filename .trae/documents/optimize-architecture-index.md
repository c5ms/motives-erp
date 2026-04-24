# 架构索引文档优化方案

## 一、优化目标

| 指标    | 当前     | 目标     | 优化幅度  |
| ----- | ------ | ------ | ----- |
| 总行数   | \~339行 | \~160行 | -53%  |
| 信息密度  | 中      | 高      | +100% |
| 上下文占用 | 高      | 低      | -55%  |

***

## 二、优化策略

### 策略1：删除冗余部分（节省\~105行）

| 删除内容     | 节省行数  | 理由                                      |
| -------- | ----- | --------------------------------------- |
| 六、状态流转索引 | \~70行 | 聚合根索引已有"关键状态"列；状态规则已有转换条件；状态机不稳定、变动率高   |
| 七、关键计算公式 | \~5行  | 与5.2计算规则重复，且不完整                         |
| 规则ID列    | \~30行 | 规则ID（ORDER-STATE-001等）无实际用途，不会在代码或文档中引用 |

### 策略2：压缩业务规则格式（节省\~50行）

**当前格式（表格）：**

```markdown
**BulkOrder**
- 提交: quotation.status=EFFECTIVE `BulkOrderActionChecker.doAuthorize()`
- 撤销: 无关联排产或所有排产可取消 `BulkOrderActionChecker.doAuthorize()`
```

**优化格式（紧凑列表）：**

```markdown
**BulkOrder**
- 提交: quotation.status=EFFECTIVE `BulkOrderActionChecker.doAuthorize()`
- 撤销: 无关联排产或所有排产可取消 `BulkOrderActionChecker.doAuthorize()`
```

**优化点：**

* 删除规则ID列

* 删除"条件"等冗余词

* 简化表达式（null检查隐含）

* 使用列表代替表格（md源文件阅读体验更好）

### 策略3：合并Service和Manager索引（节省\~15行）

**当前：** 两个独立表格，重复领域分类

**优化：** 按领域分组，Service和Manager合并展示

```markdown
## 三、领域服务索引

### bulk（订单域）
Service: BulkOrderService, BulkQuotationService, BulkBudgetService...
Manager: 无

### production（生产域）
Service: ProductionScheduleService, ProductionContractService...
Manager: ProductionManager - 排产生命周期、合同关联、核料流程 `ProductionManager.java`
```

### 策略4：精简元信息（节省\~5行）

**当前：**

```markdown
> **文档定位**：AI 开发入口，提供聚合根、Service、Manager、业务规则、状态流转的快速索引
> **目标读者**：AI 助手、开发人员
> **最后更新**：2026-04-22
> **基准代码版本**：`d24bc7f29`
```

**优化：**

```markdown
> AI开发入口 | 更新: 2026-04-22 | 版本: d24bc7f29
```

### 策略5：精简聚合根索引（节省\~10行）

**当前：** 5列表格

**优化：** 删除"领域"列（已按领域分组），精简"核心职责"描述

```markdown
| 类名 | 中文名 | 核心职责 | 关键状态 |
|------|--------|----------|----------|
| BulkOrder | 大货订单 | 订单全生命周期管理 | DRAFT → EFFECTIVE → DELIVERED → REVOKED |
```

***

## 三、优化后文档结构

```markdown
# 代码导航索引

> AI开发入口 | 更新: 2026-04-22 | 版本: d24bc7f29

## 一、领域模型图
（Mermaid图，保持不变，~50行）

## 二、聚合根索引
（紧凑表格，~40行）

## 三、领域服务索引
（按领域分组，Service+Manager合并，~40行）

## 四、业务规则索引
### 4.1 状态规则（紧凑列表，~15行）
### 4.2 计算规则（紧凑列表，~15行）
```

**总计：\~160行（节省179行，-53%）**

***

## 四、实施步骤

### 步骤1：删除冗余部分

* [ ] 删除"六、状态流转索引"

* [ ] 删除"七、关键计算公式"

* [ ] 删除业务规则的"规则ID"列

### 步骤2：精简元信息

* [ ] 压缩文档头部元信息为单行

### 步骤3：优化聚合根索引

* [ ] 删除"领域"列（已按领域分组）

* [ ] 精简"核心职责"描述

### 步骤4：合并Service和Manager索引

* [ ] 创建"三、领域服务索引"

* [ ] 按领域分组展示Service和Manager

* [ ] Manager添加职责摘要和代码位置

### 步骤5：压缩业务规则格式

* [ ] 4.1状态规则改为紧凑列表格式

* [ ] 4.2计算规则改为紧凑列表格式

* [ ] 删除规则ID，精简描述

***

## 五、优化效果预估

| 维度          | 优化前    | 优化后    | 提升      |
| ----------- | ------ | ------ | ------- |
| **行数**      | 339行   | \~160行 | -53%    |
| **字符数**     | \~12KB | \~6KB  | -50%    |
| **Token消耗** | \~4000 | \~2000 | -50%    |
| **信息完整度**   | 100%   | 100%   | 无损      |
| **可维护性**    | 中      | 高      | 删除不稳定部分 |

***

## 六、格式对比示例

### 业务规则格式对比

**当前格式（表格）：**

```markdown
| 规则ID | 规则名称 | 适用实体 | 验证条件 | 代码位置 |
|--------|----------|----------|----------|----------|
| ORDER-STATE-001 | 订单提交条件 | BulkOrder | quotation != null && quotation.status == EFFECTIVE | `BulkOrderActionChecker.doAuthorize()` |
| ORDER-STATE-002 | 订单撤销条件 | BulkOrder | 无关联排产 或 所有关联排产可取消 | `BulkOrderActionChecker.doAuthorize()` |
```

（每条规则占1行，加上表头和分隔线共4行）

**优化格式（紧凑列表）：**

```markdown
### 4.1 状态规则

**BulkOrder**
- 提交: quotation.status=EFFECTIVE `BulkOrderActionChecker.doAuthorize()`
- 撤销: 无关联排产或所有排产可取消 `BulkOrderActionChecker.doAuthorize()`
- 交付: shipment.isLastShipment=true `ProductionManager.syncDeliveryStatus()`

**ProductionSchedule**
- 提交: factory/deliveryDate/unitPrice/scheduleQty已填写 `ProductionScheduleActionChecker.doAuthorize()`
- 拆分: status=DRAFT `ProductionScheduleActionChecker.doAuthorize()`
```

（按实体分组，每条规则1行，无表头开销）

### 计算规则格式对比

**当前格式（表格）：**

```markdown
| 规则ID | 规则名称 | 计算公式 | 代码位置 |
|--------|----------|----------|----------|
| ORDER-CALC-001 | 订单总数量计算 | totalOrderQuantity = Σ(item.totalQuantity) | `BulkOrder.tidy()` |
| ORDER-CALC-002 | 订单总金额计算 | totalOrderAmount = unitPrice × totalOrderQuantity | `BulkOrder.tidy()` |
```

**优化格式（紧凑列表）：**

```markdown
### 4.2 计算规则

**BulkOrder**
- 总数量: Σ(item.totalQuantity) `BulkOrder.tidy()`
- 总金额: unitPrice × totalOrderQuantity `BulkOrder.tidy()`

**ProductionSchedule**
- 排产数量: Σ(item.scheduleQty) `ProductionSchedule.tidy()`
- 加工费: unitPrice × scheduleQty `ProductionSchedule.tidy()`
```

***

## 七、风险与权衡

| 风险        | 影响 | 缓解措施              |
| --------- | -- | ----------------- |
| 紧凑格式可读性下降 | 低  | AI不需要人类可读性，信息完整即可 |
| 状态流转信息丢失  | 无  | 聚合根索引+状态规则已覆盖核心信息 |
| 规则ID删除    | 无  | 规则ID从未被引用，删除无影响   |

***

## 八、备选方案

### 方案A：激进压缩（\~100行）

* 所有表格改为纯文本列表

* 删除所有代码位置链接

* 合并状态规则和计算规则

**优点：** 最省空间
**缺点：** 丢失代码导航能力，不推荐

### 方案B：保守优化（\~250行）

* 仅删除状态流转索引和关键计算公式

* 保持其他格式不变

**优点：** 风险最低
**缺点：** 优化幅度有限

### 方案C：推荐方案（\~160行）

* 删除冗余部分（状态流转索引、关键计算公式、规则ID）

* 压缩业务规则格式（表格→列表）

* 合并Service/Manager索引

* 精简元信息和聚合根索引

**优点：** 平衡信息密度和可维护性
**缺点：** 需要调整格式习惯
