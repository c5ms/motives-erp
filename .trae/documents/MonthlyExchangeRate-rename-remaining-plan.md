# MonthlyExchangeRate → ExchangeRate 重构剩余工作计划

## 一、已完成工作（用户处理）

| 项目 | 状态 |
|------|------|
| ExchangeRate.java 实体类重命名 | ✅ 已完成 |
| ExchangeRateRepository.java 重命名 | ✅ 已完成 |
| ExchangeRateMonthDto.java 重命名 | ✅ 已完成 |
| ExchangeRateSummaryDto.java 重命名 | ✅ 已完成 |
| 后端所有引用更新 | ✅ 已完成 |

## 二、待完成工作

### 2.1 后端（1处）

| 文件 | 修改内容 | 说明 |
|------|----------|------|
| ExchangeRate.java | `@Table(name = "sys_monthly_exchange_rate")` → `@Table(name = "sys_exchange_rate")` | 表名需同步更新 |

### 2.2 前端（4处）

| 操作 | 文件路径 | 修改内容 |
|------|----------|----------|
| git mv + 修改 | MonthlyExchangeRateSummaryDto.ts → ExchangeRateSummaryDto.ts | 接口名 `MonthlyExchangeRateSummaryDto` → `ExchangeRateSummaryDto` |
| git mv + 修改 | MonthlyExchangeRateMonthDto.ts → ExchangeRateMonthDto.ts | 接口名 `MonthlyExchangeRateMonthDto` → `ExchangeRateMonthDto` |
| 修改 | exchangeRateApi.ts | 更新 import 和类型引用 |
| 修改 | ExchangeRateMgr.vue | 更新 import 和类型引用 |

## 三、执行步骤

### 步骤1：修改后端表名

```bash
# 修改 ExchangeRate.java 的 @Table 注解
```

### 步骤2：前端 DTO 文件重命名

```bash
cd motives-erp-ui
git mv src/application/model/dto/MonthlyExchangeRateSummaryDto.ts src/application/model/dto/ExchangeRateSummaryDto.ts
git mv src/application/model/dto/MonthlyExchangeRateMonthDto.ts src/application/model/dto/ExchangeRateMonthDto.ts
```

### 步骤3：修改前端 DTO 接口名

- ExchangeRateSummaryDto.ts: `MonthlyExchangeRateSummaryDto` → `ExchangeRateSummaryDto`
- ExchangeRateMonthDto.ts: `MonthlyExchangeRateMonthDto` → `ExchangeRateMonthDto`

### 步骤4：更新前端引用

- exchangeRateApi.ts: 更新 import 和泛型类型
- ExchangeRateMgr.vue: 更新 import 和泛型类型

### 步骤5：验证

```bash
# 后端编译
cd motives-erp-service && ./mvnw compile

# 前端类型检查
cd motives-erp-ui && npm run typecheck
```

## 四、数据库迁移脚本

```sql
-- 表重命名（生产环境需 DBA 审核）
ALTER TABLE sys_monthly_exchange_rate RENAME TO sys_exchange_rate;
```

## 五、影响文件统计

| 层级 | 文件数 | 说明 |
|------|--------|------|
| 后端 | 1 | 表名修改 |
| 前端 | 4 | DTO重命名(2) + 引用更新(2) |
| **总计** | **5** | - |