---
description: 后台权限功能开发
---

为 $1 开发权限控制功能
$2

严格按照工作步骤一步步分析和执行，先做方案，跟用户确认好之后再实际开发

---

## 输入

用户需要提供：
- **目标开发的业务单据**（系统现有实体）：如 MaterialPurchaseContract、PaymentRequest
- **其他注意点** 


如果用户没有提供明确输入，使用 **question** 工具询问。

---
- 第一步：检查前端mgr界面的权限控制，如果是用xxxService.ts的情况，先规划改为后台 Action + ActionChecker的机制 参考 com.motiveschina.erp.application.actions 和 doc/backend/model.md 中的action 机制
- 第二步：在 前端 motives-erp-ui/src/application/common/permissions.ts 和后端 com.motiveschina.erp.application.common.Permissions 注册权限控制点
- 第三步： 在系统菜单注册权限控制点 类似 `   {label: "大货报价", name: SystemPages.bulk_quotation_mgr, path: "/BulkQuotationMgr", component: BulkQuotationMgr,permission: permissions.bulkOrder},`
- 第四步： 