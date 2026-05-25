# CustomsAcceptance 注释与文案优化计划

## 一、问题分析

### 1. 命名不一致问题

| 位置              | 当前文案   | 文件                                                                                                                                                                  |
| --------------- | ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 领域实体类注释         | `报关受理` | [CustomsAcceptance.java:27](file:///d:/codes/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/customs/CustomsAcceptance.java#L27) |
| Controller      | `关务受理` | CustomsAcceptanceController.java                                                                                                                                    |
| DTO             | `关务受理` | CustomsAcceptanceDto.java                                                                                                                                           |
| Service         | `关务受理` | CustomsAcceptanceService.java                                                                                                                                       |
| DomainConstants | `关务受理` | DomainConstants.java:36                                                                                                                                             |
| 前端所有文案          | `关务受理` | 多个 Vue 文件                                                                                                                                                           |

### 2. 业务含义分析

根据代码分析，`CustomsAcceptance` 的业务定位是：

* 船务部门对报关相关业务的处理单据

* 关联出运委托，生成报关单据、发票、箱单、合同

* 管理申报要素、利润账、台账等

**"关务受理" vs "报关受理"**：

* "报关受理" 强调具体的报关动作

* "关务受理" 强调关务管理的整体概念，更符合实际业务范围

### 3. 结论

应统一使用 **"关务受理"**，因为：

1. 绝大多数代码已使用此命名
2. 更准确描述业务范围（不仅是报关，还包括发票、箱单、合同等）
3. 与前端文案保持一致

***

## 二、优化任务

### 任务1：修改领域实体类注释

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/customs/CustomsAcceptance.java`

**修改内容**:

```java
// 修改前
/**
 * 报关受理
 * <p>
 * 业务定位：船务部门对报关相关业务的处理单据
 */

// 修改后
/**
 * 关务受理
 * <p>
 * 业务定位：船务部门对关务相关业务的处理单据
 */
```

***

## 三、影响范围

### 需要修改的文件

| 文件                     | 修改内容                          |
| ---------------------- | ----------------------------- |
| CustomsAcceptance.java | 类注释从"报关受理"改为"关务受理"，业务定位描述同步调整 |

### 无需修改的文件

以下文件已正确使用"关务受理"：

* CustomsAcceptanceController.java ✅

* CustomsAcceptanceDto.java ✅

* CustomsAcceptanceService.java ✅

* DomainConstants.java ✅

* 所有前端 Vue 文件 ✅

***

## 四、验证步骤

1. 执行 `./mvnw test` 确保后台测试通过
2. 执行 `npm run typecheck` 确保前端类型正确

