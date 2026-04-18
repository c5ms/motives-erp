# BillFee 费用登记模块优化 - 问题与方案总结

> 创建时间：2026-04-18
> 状态：开发中

---

## 一、背景

**业务含义**：BillFee 用于登记非主线业务的其他费用（杂项费用），支持多种收款方类型。

**当前问题**：原实现仅支持供应商作为收款方，需扩展为支持所有合作方（供应商、加工厂、客户、货代、第三方公司）。

---

## 二、已完成修改

### 2.1 统一收款方类型枚举

| 修改项 | 文件 | 状态 |
|--------|------|------|
| 创建公共枚举 | `domain/shared/model/PayeeType.java` | ✅ 已完成 |
| 删除旧枚举 | `BillFeePayeeType.java`、`LogisticsBillRequestPayeeType.java` | ✅ 已完成 |
| 前端枚举 | `enums/PayeeType.ts` | ✅ 已完成 |
| 字典注册 | `SysDictionary.ts` | ✅ 已完成 |

**PayeeType 枚举值**：
- SUPPLIER（供应商）
- FACTORY（加工厂）
- CUSTOMER（客户）
- FORWARDER（货代）
- THIRD_COMPANY（第三方公司）

### 2.2 BillFee 实体扩展

| 修改项 | 文件 | 状态 |
|--------|------|------|
| 新增字段 | `BillFee.java` (+factory/customer/forwarder/thirdCompany) | ✅ 已完成 |
| DTO 扩展 | `BillFeeDto.java/.ts` | ✅ 已完成 |
| Converter | `BillFeeConverter.java` | ✅ 已完成 |
| Service | `BillFeeService.java`（根据 payeeType 设置对应合作方）| ✅ 已完成 |
| Query | `BillFeeQuery.java` | ✅ 已完成 |

### 2.3 LogisticsBillRequest 联动修改

| 修改项 | 文件 | 状态 |
|--------|------|------|
| payeeType 类型 | `LogisticsBillRequest.java` | ✅ 已完成 |
| DTO | `LogisticsBillRequestDto.java` | ✅ 已完成 |
| Query | `LogisticsBillRequestQuery.java` | ✅ 已完成 |
| Service/Converter | 相关导入修改 | ✅ 已完成 |

### 2.4 前端交互

| 修改项 | 文件 | 状态 |
|--------|------|------|
| 动态选择器 | `BillFeeEdit.vue`（收款方类型下拉 + 动态切换选择器）| ✅ 已完成 |
| 空状态优化 | 已登记费用无数据时显示 el-empty | ✅ 已完成 |

**前端交互逻辑**：
```vue
<el-form-item label="收款方类型" prop="payeeType">
  <app-dict-select v-model="editor.data.payeeType" :dictionary="SysDictionary.PayeeType" @change="handlePayeeTypeChange"/>
</el-form-item>
<el-form-item label="收款方" :prop="payeeProp">
  <supplier-select-v2 v-if="editor.data.payeeType === 'SUPPLIER'" v-model="editor.data.supplierId"/>
  <factory-select-v2 v-if="editor.data.payeeType === 'FACTORY'" v-model="editor.data.factoryId"/>
  <customer-select-v2 v-if="editor.data.payeeType === 'CUSTOMER'" v-model="editor.data.customerId"/>
  <forwarder-select-v2 v-if="editor.data.payeeType === 'FORWARDER'" v-model="editor.data.forwarderId"/>
  <third-company-select v-if="editor.data.payeeType === 'THIRD_COMPANY'" v-model="editor.data.thirdCompanyId"/>
</el-form-item>
```

### 2.5 编译验证

| 检查项 | 结果 |
|--------|------|
| 后端编译 | ✅ 通过 |
| 前端类型检查 | ✅ 通过 |

---

## 三、待执行修改

### 3.1 字段重命名（用户已确认）

| 当前字段 | 新字段名 | 原因 | 影响范围 |
|----------|----------|------|----------|
| `company` | `payerCompany` | 更语义化表达"付款方公司" | 后端+前端+数据库 |
| `thirdCompany` | `thirdPartyCompany` | 更清晰表达"第三方公司" | 后端+前端+数据库 |

**涉及文件**：
- 后端：`BillFee.java`、`BillFeeDto.java`、`BillFeeConverter.java`、`BillFeeService.java`、`BillFeeQuery.java`
- 前端：`BillFeeDto.ts`、`BillFeeEdit.vue`

### 3.2 类名重命名（待用户最终确认）

**问题分析**：
- `BillFee` 只表达"费用单据"，未体现"非主线业务其他费用"的业务含义
- 与系统中其他 Fee 实体（ProductionContractFee、MaterialPurchaseContractFee）混淆
- 缺少业务场景前缀，不够语义化

**候选方案**：

| 命名 | 说明 | 优点 | 缺点 |
|------|------|------|------|
| `MiscFeeRegistration` | 杂项费用登记单 | 语义化最强，体现"登记"概念 | 较长 |
| `OtherFeeBill` | 其他费用单据 | 保持 Bill 前缀风格 | Bill 不够语义化 |
| `MiscFee` | 杂项费用 | 最简洁 | Fee 与其他费用项目混淆 |
| `BillFee` | 保持现状 | 无修改成本 | 命名问题未解决 |

**用户倾向**：考虑 `OtherFee`，但存在 Fee 与费用项目混淆问题。

**影响分析**（如果重命名）：
- 后端：类名、Status/PayerType 枚举、Repository、Service、Controller、Converter、Dto、Query
- 前端：枚举文件、DTO 文件、Vue 页面、API 文件
- 数据库：表名 `bill_fee` → `misc_fee_registration`（或保持不变）

### 3.3 注释补充

| 文件 | 当前问题 | 补充内容 |
|------|----------|----------|
| `BillFee.java` | 缺少类注释 | 添加：职责、核心概念、业务场景 |
| `BillFee.java` | 字段注释不准确 | 修正：bulkOrderId（关联大货订单ID）、userId（业务人员ID）、deptId（业务人员所属部门ID）|
| `BillFeeStatus.java` | 缺少类注释 + label | 添加：类注释 + 枚举 label 定义 |
| `PayeeType.java` | 缺少类注释 | 添加：公共收款方类型枚举说明 |
| `BillFeeService.java` | 缺少类/方法注释 | 添加：类注释 + 方法业务规则注释（金额必须大于0、状态流转规则）|
| `BillFeeConverter.java` | 缺少类注释 | 添加：DTO 转换器说明 |
| `BillFeeRepository.java` | 缺少类注释 | 添加：Repository 说明 |

---

## 四、数据库迁移脚本

```sql
-- 新增收款方字段
ALTER TABLE bill_fee ADD COLUMN factory_id BIGINT;
ALTER TABLE bill_fee ADD COLUMN customer_id BIGINT;
ALTER TABLE bill_fee ADD COLUMN forwarder_id BIGINT;
ALTER TABLE bill_fee ADD COLUMN third_party_company_id BIGINT;

-- 字段重命名
ALTER TABLE bill_fee CHANGE COLUMN company_id payer_company_id BIGINT;
ALTER TABLE bill_fee CHANGE COLUMN third_company_id third_party_company_id BIGINT;

-- 外键约束
ALTER TABLE bill_fee ADD CONSTRAINT FK_bill_fee_factory FOREIGN KEY (factory_id) REFERENCES sys_factory(id);
ALTER TABLE bill_fee ADD CONSTRAINT FK_bill_fee_customer FOREIGN KEY (customer_id) REFERENCES sys_customer(id);
ALTER TABLE bill_fee ADD CONSTRAINT FK_bill_fee_forwarder FOREIGN KEY (forwarder_id) REFERENCES sys_forwarder(id);
ALTER TABLE bill_fee ADD CONSTRAINT FK_bill_fee_third_party_company FOREIGN KEY (third_party_company_id) REFERENCES sys_third_company(id);
```

**注意**：如果类名重命名，需额外执行：
```sql
ALTER TABLE bill_fee RENAME TO misc_fee_registration;  -- 或其他表名
```

---

## 五、执行顺序

1. **类名重命名确认**：用户确认最终命名方案
2. **字段重命名**：company → payerCompany, thirdCompany → thirdPartyCompany
3. **注释补充**：按清单补充各文件注释
4. **数据库迁移**：执行 SQL 脚本
5. **验证**：后端编译 + 前端类型检查 + 功能测试

---

## 六、风险提示

| 风险项 | 说明 | 缓解措施 |
|--------|------|----------|
| 类名重命名影响面大 | 涉及后端所有相关类、前端 DTO/Vue、数据库表名 | 使用 IDE 重命名功能 + 逐文件检查 |
| 数据库迁移 | 生产环境需谨慎执行 | 先在开发环境验证，备份生产数据 |
| 前端动态选择器 | 多选择器切换可能有状态残留 | handlePayeeTypeChange 清空所有 ID |

---

## 七、附录：系统中其他费用实体对比

| 实体 | 业务场景 | 命名特点 | 是否独立单据 |
|------|----------|----------|--------------|
| LogisticsBillRequest | 物流费用账单 | 有业务场景前缀 + Request（申请单）| 是 |
| ProductionContractFee | 生产合同费用 | 嵌入在合同中 | 否 |
| MaterialPurchaseContractFee | 采购合同费用 | 嵌入在合同中 | 否 |
| DeliveryBookingFee | 订舱费用 | 嵌入在订舱单中 | 否 |
| BillFee | 其他费用登记 | 无业务场景前缀，泛化命名 | 是 |

---

## 八、下一步行动

**待用户确认**：
1. 类名重命名最终方案（MiscFeeRegistration / OtherFeeBill / MiscFee / 保持 BillFee）
2. 是否立即执行字段重命名和注释补充

**确认后执行**：
- 字段重命名（company → payerCompany, thirdCompany → thirdPartyCompany）
- 注释补充
- 数据库迁移