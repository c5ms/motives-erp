# MonthlyTaxRate → TariffRate 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| MonthlyTaxRate | TariffRate | 领域实体 | 后端领域层 |
| MonthlyTaxRateRepository | TariffRateRepository | Repository | 后端领域层 |
| MonthlyTaxRateService | TariffRateService | Service | 后端应用层 |
| MonthlyTaxRateController | TariffRateController | Controller | 后端应用层 |
| MonthlyTaxRateCountryDto | TariffRateCountryDto | DTO | 后端/前端 |
| MonthlyTaxRateSummaryDto | TariffRateSummaryDto | DTO | 后端/前端 |
| monthlyTaxRateApi | tariffRateApi | API封装 | 前端 |
| MonthlyTaxRateMgr | TariffRateMgr | Vue组件 | 前端 |
| monthly_tax_rate_mgr | tariff_rate_mgr | 页面常量 | 前端 |

## 二、文件操作清单

### 后端文件（用户修改实体，我负责其余）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| **用户修改** | `domain/sys/tax/MonthlyTaxRate.java` → `TariffRate.java` | 实体类重命名 |
| 重命名 | `domain/sys/tax/MonthlyTaxRateRepository.java` → `TariffRateRepository.java` | Repository |
| 重命名 | `application/service/MonthlyTaxRateService.java` → `TariffRateService.java` | Service |
| 重命名 | `application/controller/MonthlyTaxRateController.java` → `TariffRateController.java` | Controller |
| 重命名 | `application/model/dto/MonthlyTaxRateCountryDto.java` → `TariffRateCountryDto.java` | DTO |
| 重命名 | `application/model/dto/MonthlyTaxRateSummaryDto.java` → `TariffRateSummaryDto.java` | DTO |
| 修改 | `application/infra/DefaultTaxRateProvider.java` | 更新引用 |
| 修改 | `application/model/vo/TaxRateMaintainResult.java` | 更新 DTO 引用 |
| 修改 | `domain/sys/tax/TaxRateItem.java` | 更新注释 |

### 前端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `application/api/monthlyTaxRateApi.ts` → `tariffRateApi.ts` | API封装 |
| 重命名 | `application/model/dto/MonthlyTaxRateSummaryDto.ts` → `TariffRateSummaryDto.ts` | DTO |
| 重命名 | `application/model/dto/MonthlyTaxRateCountryDto.ts` → `TariffRateCountryDto.ts` | DTO |
| 重命名 | `application/view/manager/MonthlyTaxRateMgr.vue` → `TariffRateMgr.vue` | Vue组件 |
| 修改 | `application/view/domain/delivery/TaxRateDetailDialog.vue` | 更新 API 引用 |
| 修改 | `application/AppDescriptor.ts` | 路由配置更新 |
| 修改 | `application/common/SystemPages.ts` | 页面常量更新 |

## 三、变量命名变更

| 原变量名 | 新变量名 | 出现位置 |
|----------|----------|----------|
| `monthlyTaxRateRepository` | `tariffRateRepository` | Service, Infra |
| `monthlyTaxRateService` | `tariffRateService` | Controller |
| `monthlyTaxRateApi` | `tariffRateApi` | Vue组件 |

## 四、API 路径变更（硬编码）

| 原 API | 新 API | 说明 |
|--------|--------|------|
| `monthlyTaxRate.maintain` | `tariffRate.maintain` | 维护税率配置 |
| `monthlyTaxRate.getByCountryAndDateRange` | `tariffRate.getByCountryAndDateRange` | 查询税率明细 |
| `monthlyTaxRate.findByCountryAndDate` | `tariffRate.findByCountryAndDate` | 查询生效税率 |
| `monthlyTaxRate.listSummaries` | `tariffRate.listSummaries` | 汇总列表 |
| `monthlyTaxRate.deleteByCountryAndDateRange` | `tariffRate.deleteByCountryAndDateRange` | 删除配置 |

## 五、数据库变更

| 原表名 | 新表名 | SQL |
|--------|--------|-----|
| `sys_monthly_tax_rate` | `sys_tariff_rate` | `ALTER TABLE sys_monthly_tax_rate RENAME TO sys_tariff_rate;` |

**注意**：表名变更需要 DBA 审核，生产环境需谨慎执行。

## 六、注释更新

| 文件 | 原注释 | 新注释 |
|------|--------|--------|
| `TariffRate.java` | "税率配置实体" | "关税税率配置实体" |
| `TariffRate.java` | "按国家和时间段维护税率数据" | "财务维护的关税税率，按国家和时间段配置" |
| `TaxRateItem.java` | "嵌入在MonthlyTaxRate的rates字段中" | "嵌入在TariffRate的rates字段中" |
| `TariffRateController.java` | "税率管理接口" | "关税税率管理接口" |

## 七、路由配置变更

| 原配置 | 新配置 |
|--------|--------|
| `path: "/MonthlyTaxRateMgr"` | `path: "/TariffRateMgr"` |
| `name: SystemPages.monthly_tax_rate_mgr` | `name: SystemPages.tariff_rate_mgr` |
| `component: MonthlyTaxRateMgr` | `component: TariffRateMgr` |
| `label: "税率"` | `label: "关税税率"` |

## 八、执行步骤

### 阶段一：用户修改实体（用户负责）
1. 重命名 `MonthlyTaxRate.java` → `TariffRate.java`
2. 更新类名、构造函数、`@Entity`、`@Table` 注解
3. 更新表名：`sys_monthly_tax_rate` → `sys_tariff_rate`
4. 更新注释：业务定位为"财务维护的关税税率"

### 阶段二：后端重构（我负责）
1. 重命名 Repository 文件和接口，更新 JPQL 中的实体名
2. 重命名 Service 文件和类，更新变量名 `monthlyTaxRateRepository` → `tariffRateRepository`
3. 重命名 Controller 文件和类，更新 API 路径和变量名
4. 重命名 DTO 文件和类
5. 更新 Infra 层引用和变量名
6. 更新 TaxRateMaintainResult 中的 DTO 引用
7. 更新 TaxRateItem 注释

### 阶段三：前端重构（我负责）
1. 重命名 API 文件，更新 API 路径和导出名称
2. 重命名 DTO 文件和接口
3. 重命名 Vue 组件，更新 API 引用
4. 更新 TaxRateDetailDialog.vue 的 API 引用
5. 更新路由配置和页面常量

### 阶段四：验证
1. 后端编译：`./mvnw compile`
2. 前端类型检查：`npm run typecheck`

## 九、验证清单

- [ ] 后端编译通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常（关税税率配置维护、查询、删除）
- [ ] API 路径正确响应
- [ ] TaxRateDetailDialog 弹窗正常显示税率明细

## 十、风险评估

| 风险项 | 等级 | 说明 |
|--------|------|------|
| 影响范围 | LOW | 仅 Tax 模块，1个直接调用者 |
| API 变更 | MEDIUM | 需同步更新前端所有调用（2个Vue组件） |
| 数据库变更 | HIGH | 生产环境需 DBA 审核 |

---

**下一步**：用户确认计划后，我将开始执行后端和前端重构。