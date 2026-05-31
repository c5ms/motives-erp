package com.motiveschina.erp.application.common;

import com.motiveschina.erp.framework.core.Permission;

/**
 * 功能权限（用于角色授权，与前端 Permission 一致）
 * 格式：主领域:子领域:动作
 */
public interface Permissions {
    // ==================== 基础 ====================
    Permission DEPT = Permission.of("组织架构", "Dept", "查询");
    Permission SYSTEM_DEPT = Permission.of("系统内组织架构", "SystemDept", "查询");
    Permission USER_DEPT = Permission.of("用户组织架构授权", "UserDept", "查询");
    Permission ROLE = Permission.of("角色", "Role", "查询");
    Permission PURCHASE_POSITION = Permission.of("采购岗位", "PurchasePosition", "查询");
    Permission PURCHASE_ROLE_AUTH = Permission.of("采购岗位授权", "PurchaseRoleAuth", "查询");
    Permission CUSTOMER = Permission.of("客户", "Customer", "查询");
    Permission SUPPLIER = Permission.of("供应商", "Supplier", "查询");
    Permission FACTORY = Permission.of("加工厂", "Factory", "查询");
    Permission FORWARDER = Permission.of("货代公司", "Forwarder", "查询");
    Permission WAREHOUSE = Permission.of("仓库", "Warehouse", "查询");
    Permission THIRD_COMPANY = Permission.of("三方公司", "ThirdCompany", "查询");
    Permission COMPANY = Permission.of("往来账户", "Company", "查询");
    Permission CLAUSE = Permission.of("条款", "Clause", "查询");
    Permission TARIFF_RATE = Permission.of("关税税率", "TariffRate", "查询");
    Permission EXCHANGE_RATE = Permission.of("汇率", "ExchangeRate", "查询");
    Permission PROFIT_RATE = Permission.of("利润率", "ProfitRate", "查询");
    Permission BIZ_DICT = Permission.of("业务字典", "BizDict", "查询");
    Permission SYS_FILE = Permission.of("系统文件", "SysFile", "查询");

    // ==================== 物料 ====================
    Permission MATERIAL_TYPE = Permission.of("物料分类", "MaterialType", "查询");
    Permission MATERIAL = Permission.of("物料档案", "Material", "查询");
    Permission MATERIAL_REGISTER_ORDER = Permission.of("物料登记", "MaterialRegisterOrder", "查询");
    Permission MATERIAL_DEV_ORDER = Permission.of("物料开发单", "MaterialDevOrder", "查询");

    // ==================== 业务部 ====================
    Permission STYLE = Permission.of("款式登记", "Style", "查询");
    Permission BULK_QUOTATION = Permission.of("大货报价", "BulkQuotation", "查询");
    Permission BULK_ORDER = Permission.of("大货订单", "BulkOrder", "查询");
    Permission BULK_BUDGET = Permission.of("大货预算", "BulkBudget", "查询");
    Permission BULK_BOM = Permission.of("物料清单", "BulkBom", "查询");
    Permission VAS_BOM = Permission.of("随单物料", "VasBom", "查询");
    Permission BULK_SHIPMENT = Permission.of("出货管理", "BulkShipment", "查询");

    // ==================== 生产 ====================
    Permission PRODUCTION_SCHEDULE = Permission.of("排产管理", "ProductionSchedule", "查询");
    Permission PRODUCTION_MATERIAL_REQUEST = Permission.of("用料跟踪", "ProductionMaterialRequest", "查询");
    Permission PRODUCTION_REPORT = Permission.of("生产日报", "ProductionReport", "查询");
    Permission PRODUCTION_CONTRACT = Permission.of("加工合同", "ProductionContract", "查询");
    Permission PRODUCTION_MATERIAL_RETURN = Permission.of("生产核料", "ProductionMaterialReturn", "查询");

    // ==================== 采购 ====================
    Permission PURCHASE_REQUEST = Permission.of("采购申请", "PurchaseRequest", "查询");
    Permission PURCHASE_SAMPLE_APPLICATION = Permission.of("调放样申请", "PurchaseSampleApplication", "查询");
    Permission MATERIAL_REQUEST = Permission.of("采购规划", "MaterialRequest", "查询");
    Permission PURCHASE_SCHEDULE = Permission.of("采购跟踪", "PurchaseSchedule", "查询");
    Permission PURCHASE_ORDER = Permission.of("采购下单", "PurchaseOrder", "查询");
    Permission MATERIAL_RECEIPT = Permission.of("采购收料", "MaterialReceipt", "查询");
    Permission MATERIAL_BATCH = Permission.of("收料跟踪", "MaterialBatch", "查询");

    // ==================== 船务 ====================
    Permission SHIPMENT_ORDER = Permission.of("出货单", "ShipmentOrder", "查询");
    Permission SHIPMENT_BOOKING = Permission.of("订舱委托", "ShipmentBooking", "查询");
    Permission EXPORT_ORDER = Permission.of("出口委托", "ExportOrder", "查询");
    Permission LOGISTICS_ACCEPTANCE = Permission.of("物流受理", "LogisticsAcceptance", "查询");
    Permission SAS_NPTS_EML = Permission.of("加贸手册", "SasNptsEml", "查询");
    Permission SAS_INVT_HEAD = Permission.of("核注清单", "SasInvtHead", "查询");

    // ==================== 库存 ====================
    Permission MATERIAL_STOCK = Permission.of("物料库存", "MaterialStock", "查询");
    Permission GARMENT_STOCK = Permission.of("成衣库存", "GarmentStock", "查询");
    Permission SAMPLE_GARMENT_STOCK = Permission.of("样衣库存", "SampleGarmentStock", "查询");
    Permission SAMPLE_GARMENT_INBOUND = Permission.of("样衣入库", "SampleGarmentInbound", "查询");
    Permission SAMPLE_GARMENT_OUTBOUND = Permission.of("样衣出库", "SampleGarmentOutbound", "查询");
    Permission SAMPLE_GARMENT_BORROW = Permission.of("样衣借出", "SampleGarmentBorrow", "查询");
    Permission MATERIAL_TRANSFER_SCHEDULE = Permission.of("调拨跟踪", "MaterialTransferSchedule", "查询");
    Permission STOCK_TRANSFER_ORDER = Permission.of("库存调拨", "StockTransferOrder", "查询");
    Permission STOCK_COLLATE_ORDER = Permission.of("库存盘点", "StockCollateOrder", "查询");

    // ==================== 财务 ====================
    Permission PURCHASE_SETTLEMENT = Permission.of("采购费结算", "PurchaseSettlement", "查询");
    Permission PRODUCTION_SETTLEMENT = Permission.of("加工费结算", "ProductionSettlement", "查询");
    Permission LOGISTICS_SETTLEMENT = Permission.of("物流结算", "LogisticsSettlement", "查询");
    Permission MATERIAL_INBOUND_LEDGER = Permission.of("物料台账", "MaterialInboundLedger", "查询");
    Permission MATERIAL_INTERCOMPANY_LEDGER = Permission.of("跨公司台账", "MaterialIntercompanyLedger", "查询");
    Permission BULK_COST = Permission.of("走货成本单", "BulkCost", "查询");
    Permission FINANCIAL_COST_REPORT = Permission.of("财务成本表", "FinancialCostReport", "查询");
    Permission DOMESTIC_SHIPMENT_COST_REPORT = Permission.of("国内走货成本报表", "DomesticShipmentCostReport", "查询");
    Permission OVERSEAS_SHIPMENT_COST_REPORT = Permission.of("国外走货成本报表", "OverseasShipmentCostReport", "查询");
    Permission AMOEBA_CONSOLIDATED_COST_REPORT = Permission.of("阿米巴成本报表", "AmoebaConsolidatedCostReport", "查询");
    Permission LOGISTICS_BILL_REQUEST = Permission.of("物流账单", "LogisticsBillRequest", "查询");
    Permission OTHER_FEE = Permission.of("费用登记", "OtherFee", "查询");
    Permission INVOICE = Permission.of("发票单据", "Invoice", "查询");
    Permission INVOICE_MATCH_REQUEST = Permission.of("发票登记", "InvoiceMatchRequest", "查询");
    Permission PAYMENT_REQUEST = Permission.of("付款申请", "PaymentRequest", "查询");
    Permission GARMENT_INVOICE_COUNTERPART = Permission.of("成衣发票对开", "GarmentInvoiceCounterpart", "查询");

    // ==================== 报表 ====================
    Permission PURCHASE_TESTING_FEE_REPORT = Permission.of("采购检测费统计表", "PurchaseTestingFeeReport", "查询");

    // ==================== 审批 ====================
    Permission PURCHASE_APPROVAL = Permission.of("采购审批", "PurchaseApproval", "查询");
    Permission PRODUCTION_APPROVAL = Permission.of("加工合同审批", "ProductionApproval", "查询");
    Permission QUOTATION_APPROVAL = Permission.of("报价单审批", "QuotationApproval", "查询");
    Permission BUDGET_APPROVAL = Permission.of("大货预算审批", "BudgetApproval", "查询");
    Permission RECEIPT_APPROVAL = Permission.of("采购收料审批", "ReceiptApproval", "查询");
    Permission PAYMENT_APPROVAL = Permission.of("付款申请审批", "PaymentApproval", "查询");
    Permission COST_APPROVAL = Permission.of("走货成本单审批", "CostApproval", "查询");
}