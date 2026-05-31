import { Permission } from '@/framework/util/Security.ts';

/** 应用内功能权限枚举（与后端 Permissions 一致） */
export default {
  // ========== 基础 ==========
  Dept: Permission.of('组织架构', 'Dept', '查询'),
  SystemDept: Permission.of('系统内组织架构', 'SystemDept', '查询'),
  UserDept: Permission.of('用户组织架构授权', 'UserDept', '查询'),
  Group: Permission.of('用户组', 'Group', '查询'),
  Role: Permission.of('角色', 'Role', '查询'),
  PurchasePosition: Permission.of('采购岗位', 'PurchasePosition', '查询'),
  PurchaseRoleAuth: Permission.of('采购岗位授权', 'PurchaseRoleAuth', '查询'),
  Customer: Permission.of('客户', 'Customer', '查询'),
  Supplier: Permission.of('供应商', 'Supplier', '查询'),
  Factory: Permission.of('加工厂', 'Factory', '查询'),
  Forwarder: Permission.of('货代公司', 'Forwarder', '查询'),
  Warehouse: Permission.of('仓库', 'Warehouse', '查询'),
  ThirdCompany: Permission.of('三方公司', 'ThirdCompany', '查询'),
  Company: Permission.of('往来账户', 'Company', '查询'),
  Clause: Permission.of('条款', 'Clause', '查询'),
  TariffRate: Permission.of('关税税率', 'TariffRate', '查询'),
  ExchangeRate: Permission.of('汇率', 'ExchangeRate', '查询'),
  ProfitRate: Permission.of('利润率', 'ProfitRate', '查询'),
  BizDict: Permission.of('业务字典', 'BizDict', '查询'),
  SysFile: Permission.of('系统文件', 'SysFile', '查询'),

  // ========== 物料 ==========
  MaterialType: Permission.of('物料分类', 'MaterialType', '查询'),
  Material: Permission.of('物料档案', 'Material', '查询'),
  MaterialRegisterOrder: Permission.of('物料登记', 'MaterialRegisterOrder', '查询'),
  MaterialDevOrder: Permission.of('物料开发单', 'MaterialDevOrder', '查询'),

  // ========== 业务部 ==========
  Style: Permission.of('款式登记', 'Style', '查询'),
  BulkQuotation: Permission.of('大货报价', 'BulkQuotation', '查询'),
  BulkOrder: Permission.of('大货订单', 'BulkOrder', '查询'),
  BulkBudget: Permission.of('大货预算', 'BulkBudget', '查询'),
  BulkBom: Permission.of('物料清单', 'BulkBom', '查询'),
  VasBom: Permission.of('随单物料', 'VasBom', '查询'),
  BulkShipment: Permission.of('出货管理', 'BulkShipment', '查询'),

  // ========== 生产 ==========
  ProductionSchedule: Permission.of('排产管理', 'ProductionSchedule', '查询'),
  ProductionMaterialRequest: Permission.of('用料跟踪', 'ProductionMaterialRequest', '查询'),
  ProductionReport: Permission.of('生产日报', 'ProductionReport', '查询'),
  ProductionContract: Permission.of('加工合同', 'ProductionContract', '查询'),
  ProductionMaterialReturn: Permission.of('生产核料', 'ProductionMaterialReturn', '查询'),

  // ========== 采购 ==========
  PurchaseRequest: Permission.of('采购申请', 'PurchaseRequest', '查询'),
  PurchaseSampleApplication: Permission.of('调放样申请', 'PurchaseSampleApplication', '查询'),
  MaterialRequest: Permission.of('采购规划', 'MaterialRequest', '查询'),
  PurchaseSchedule: Permission.of('采购跟踪', 'PurchaseSchedule', '查询'),
  PurchaseOrder: Permission.of('采购下单', 'PurchaseOrder', '查询'),
  MaterialReceipt: Permission.of('采购收料', 'MaterialReceipt', '查询'),
  MaterialBatch: Permission.of('收料跟踪', 'MaterialBatch', '查询'),

  // ========== 船务 ==========
  ShipmentOrder: Permission.of('出货单', 'ShipmentOrder', '查询'),
  ShipmentBooking: Permission.of('订舱委托', 'ShipmentBooking', '查询'),
  ExportOrder: Permission.of('出口委托', 'ExportOrder', '查询'),
  LogisticsAcceptance: Permission.of('物流受理', 'LogisticsAcceptance', '查询'),
  SasNptsEml: Permission.of('加贸手册', 'SasNptsEml', '查询'),
  SasInvtHead: Permission.of('核注清单', 'SasInvtHead', '查询'),

  // ========== 库存 ==========
  MaterialStock: Permission.of('物料库存', 'MaterialStock', '查询'),
  GarmentStock: Permission.of('成衣库存', 'GarmentStock', '查询'),
  SampleGarmentStock: Permission.of('样衣库存', 'SampleGarmentStock', '查询'),
  SampleGarmentInbound: Permission.of('样衣入库', 'SampleGarmentInbound', '查询'),
  SampleGarmentOutbound: Permission.of('样衣出库', 'SampleGarmentOutbound', '查询'),
  SampleGarmentBorrow: Permission.of('样衣借出', 'SampleGarmentBorrow', '查询'),
  MaterialTransferSchedule: Permission.of('调拨跟踪', 'MaterialTransferSchedule', '查询'),
  StockTransferOrder: Permission.of('库存调拨', 'StockTransferOrder', '查询'),
  StockCollateOrder: Permission.of('库存盘点', 'StockCollateOrder', '查询'),

  // ========== 财务 ==========
  PurchaseSettlement: Permission.of('采购费结算', 'PurchaseSettlement', '查询'),
  ProductionSettlement: Permission.of('加工费结算', 'ProductionSettlement', '查询'),
  LogisticsSettlement: Permission.of('物流结算', 'LogisticsSettlement', '查询'),
  MaterialInboundLedger: Permission.of('物料台账', 'MaterialInboundLedger', '查询'),
  MaterialIntercompanyLedger: Permission.of('跨公司台账', 'MaterialIntercompanyLedger', '查询'),
  BulkCost: Permission.of('走货成本单', 'BulkCost', '查询'),
  FinancialCostReport: Permission.of('财务成本表', 'FinancialCostReport', '查询'),
  DomesticShipmentCostReport: Permission.of('国内走货成本报表', 'DomesticShipmentCostReport', '查询'),
  OverseasShipmentCostReport: Permission.of('国外走货成本报表', 'OverseasShipmentCostReport', '查询'),
  AmoebaConsolidatedCostReport: Permission.of('阿米巴成本报表', 'AmoebaConsolidatedCostReport', '查询'),
  LogisticsBillRequest: Permission.of('物流账单', 'LogisticsBillRequest', '查询'),
  OtherFee: Permission.of('费用登记', 'OtherFee', '查询'),
  Invoice: Permission.of('发票单据', 'Invoice', '查询'),
  InvoiceMatchRequest: Permission.of('发票登记', 'InvoiceMatchRequest', '查询'),
  PaymentRequest: Permission.of('付款申请', 'PaymentRequest', '查询'),
  GarmentInvoiceCounterpart: Permission.of('成衣发票对开', 'GarmentInvoiceCounterpart', '查询'),

  // ========== 报表 ==========
  PurchaseTestingFeeReport: Permission.of('采购检测费统计表', 'PurchaseTestingFeeReport', '查询'),

  // ========== 审批 ==========
  PurchaseApproval: Permission.of('采购审批', 'PurchaseApproval', '查询'),
  ProductionApproval: Permission.of('加工合同审批', 'ProductionApproval', '查询'),
  QuotationApproval: Permission.of('报价单审批', 'QuotationApproval', '查询'),
  BudgetApproval: Permission.of('大货预算审批', 'BudgetApproval', '查询'),
  ReceiptApproval: Permission.of('采购收料审批', 'ReceiptApproval', '查询'),
  PaymentApproval: Permission.of('付款申请审批', 'PaymentApproval', '查询'),
  CostApproval: Permission.of('走货成本单审批', 'CostApproval', '查询'),
};