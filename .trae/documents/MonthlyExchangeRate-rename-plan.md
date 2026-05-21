# MonthlyExchangeRate → ExchangeRate 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| MonthlyExchangeRate | ExchangeRate | 实体类 | 领域层 |
| MonthlyExchangeRateRepository | ExchangeRateRepository | Repository | 领域层 |
| MonthlyExchangeRateMonthDto | ExchangeRateMonthDto | DTO | 后端应用层/前端 |
| MonthlyExchangeRateSummaryDto | ExchangeRateSummaryDto | DTO | 后端应用层/前端 |
| monthlyExchangeRateRepository | exchangeRateRepository | 变量名 | 多处注入点 |

## 二、文件操作清单

### 后端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/sys/exchange/MonthlyExchangeRate.java → ExchangeRate.java | 实体类 |
| 重命名 | domain/sys/exchange/MonthlyExchangeRateRepository.java → ExchangeRateRepository.java | Repository |
| 重命名 | application/model/dto/MonthlyExchangeRateMonthDto.java → ExchangeRateMonthDto.java | DTO |
| 重命名 | application/model/dto/MonthlyExchangeRateSummaryDto.java → ExchangeRateSummaryDto.java | DTO |
| 修改 | application/service/ExchangeRateService.java | 更新引用 |
| 修改 | application/controller/ExchangeRateController.java | 更新引用 |
| 修改 | application/infra/DefaultExchangeRateProvider.java | 更新引用 |
| 修改 | application/manager/PriceCalculator.java | 更新引用 |
| 修改 | application/converter/MaterialShipmentConverter.java | 更新引用 |
| 修改 | application/service/support/LogisticsFeeAllocator.java | 更新引用 |

### 前端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | application/model/dto/MonthlyExchangeRateSummaryDto.ts → ExchangeRateSummaryDto.ts | DTO |
| 重命名 | application/model/dto/MonthlyExchangeRateMonthDto.ts → ExchangeRateMonthDto.ts | DTO |
| 修改 | application/api/exchangeRateApi.ts | 更新引用 |
| 修改 | application/view/manager/ExchangeRateMgr.vue | 更新引用 |

## 三、字段映射表

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| 无字段变更 | - | - | 本次重构仅涉及类名/变量名，DTO字段保持不变 |

**说明**：本次重构仅涉及类名和变量名重命名，DTO 字段（year、month、currencyCount、maintainedBy、maintainedAt、rates）保持不变，无需字段映射。

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| exchangeRate.listMonthSummaries | 保持不变 | API 路径已使用 ExchangeRate |
| exchangeRate.getByYearMonth | 保持不变 | API 路径已使用 ExchangeRate |
| exchangeRate.maintain | 保持不变 | API 路径已使用 ExchangeRate |
| exchangeRate.copyFromLastMonth | 保持不变 | API 路径已使用 ExchangeRate |
| exchangeRate.listEnabledCurrencies | 保持不变 | API 路径已使用 ExchangeRate |

**说明**：API 路径已使用 `exchangeRate` 前缀，无需变更。

## 五、数据库变更

| 原表名 | 新表名 | SQL |
|--------|--------|-----|
| sys_monthly_exchange_rate | sys_exchange_rate | `ALTER TABLE sys_monthly_exchange_rate RENAME TO sys_exchange_rate;` |

**说明**：表名需要变更，但列名保持不变（year、month、currency、rate、maintained_by、maintained_at）。

## 六、执行步骤

### 6.1 后端领域层重构

1. 重命名实体类文件 `MonthlyExchangeRate.java` → `ExchangeRate.java`
   - 修改类名
   - 修改 `@Entity` 名称（如有）
   - 修改 `@Table` 表名属性

2. 重命名 Repository 文件 `MonthlyExchangeRateRepository.java` → `ExchangeRateRepository.java`
   - 修改接口名
   - 修改泛型参数 `MonthlyExchangeRate` → `ExchangeRate`
   - 修改 JPQL 查询中的实体名

### 6.2 后端应用层重构

3. 重命名 DTO 文件
   - `MonthlyExchangeRateMonthDto.java` → `ExchangeRateMonthDto.java`
   - `MonthlyExchangeRateSummaryDto.java` → `ExchangeRateSummaryDto.java`

4. 更新 Service 层引用
   - ExchangeRateService.java

5. 更新 Controller 层引用
   - ExchangeRateController.java

6. 更新 Infra 层引用
   - DefaultExchangeRateProvider.java

7. 更新 Manager 层引用
   - PriceCalculator.java

8. 更新 Converter 层引用
   - MaterialShipmentConverter.java

9. 更新 Service support 层引用
   - LogisticsFeeAllocator.java

### 6.3 前端重构

10. 重命名前端 DTO 文件
    - `MonthlyExchangeRateSummaryDto.ts` → `ExchangeRateSummaryDto.ts`
    - `MonthlyExchangeRateMonthDto.ts` → `ExchangeRateMonthDto.ts`

11. 更新 API 文件引用
    - exchangeRateApi.ts

12. 更新页面组件引用
    - ExchangeRateMgr.vue

### 6.4 验证

13. 后端编译验证：`./mvnw compile`
14. 前端类型检查：`npm run typecheck`

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
- [ ] 数据库迁移脚本已生成

## 八、风险评估

| 风险项 | 风险等级 | 说明 |
|--------|----------|------|
| JPQL 查询实体名 | 低 | 2处 JPQL 需更新实体名 |
| 跨模块引用 | 低 | 6处注入点需更新变量名 |
| 前端 DTO 引用 | 低 | 4处 import 需更新 |
| 数据库表名 | 中 | 需执行迁移脚本，生产环境需 DBA 审核 |

## 九、影响文件统计

| 层级 | 文件数 | 说明 |
|------|--------|------|
| 后端领域层 | 2 | 实体类 + Repository |
| 后端应用层 | 8 | DTO(2) + Service + Controller + Infra + Manager + Converter + Support |
| 前端 UI 层 | 4 | DTO(2) + API + Vue组件 |
| **总计** | **14** | - |