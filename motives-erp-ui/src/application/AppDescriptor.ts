import {markRaw} from "vue";
import {CollectionTag, Coin, CreditCard, DataLine, HomeFilled, House, Operation, Setting, Ship, ShoppingCart, Stamp, Tickets, Tools} from "@element-plus/icons-vue";
import Analysis from "@/application/view/analysis/Analysis.vue";
import {createApplication} from "@/framework/util/Application.ts";
import {SystemPages} from "@/application/common/SystemPages";
import CompanyMgr from "@/application/view/manager/CompanyMgr.vue";
import SupplierMgr from "@/application/view/manager/SupplierMgr.vue";
import CustomerMgr from "@/application/view/manager/CustomerMgr.vue";
import MaterialMgr from "@/application/view/manager/MaterialMgr.vue";
import ClauseMgr from "@/application/view/manager/ClauseMgr.vue";
import BizDictMgr from "@/application/view/manager/BizDictMgr.vue";
import StyleMgr from "@/application/view/manager/StyleMgr.vue";
import FactoryMgr from "@/application/view/manager/FactoryMgr.vue";
import ThirdCompanyMgr from "@/application/view/manager/ThirdCompanyMgr.vue";
import ForwarderMgr from "@/application/view/manager/ForwarderMgr.vue";
import WarehouseMgr from "@/application/view/manager/WarehouseMgr.vue";
import BulkOrderMgr from "@/application/view/manager/BulkOrderMgr.vue";
import BulkQuotationMgr from "@/application/view/manager/BulkQuotationMgr.vue";
import BulkBomMgr from "@/application/view/manager/BulkBomMgr.vue";
import VasBomMgr from "@/application/view/manager/VasBomMgr.vue";
import BulkBudgetMgr from "@/application/view/manager/BulkBudgetMgr.vue";
import ProductionScheduleMgr from "@/application/view/manager/ProductionScheduleMgr.vue";
import SysFileMgr from "@/application/view/manager/SysFileMgr.vue";
import MaterialPurchaseSettlementMgr from "@/application/view/manager/MaterialPurchaseSettlementMgr.vue";
import DeliveryBookingSettlementMgr from "@/application/view/manager/DeliveryBookingSettlementMgr.vue";
import NotFound from "@/application/page/NotFound.vue";
import ProductionContractMgr from "@/application/view/manager/ProductionContractMgr.vue";
import ProductionReportMgr from "@/application/view/manager/ProductionReportMgr.vue";
import ProductionMaterialReturnMgr from "@/application/view/manager/ProductionMaterialReturnMgr.vue";
import ProductionTransferMgr from "@/application/view/manager/ProductionTransferMgr.vue";
import ProductionMaterialRequestMgr from "@/application/view/manager/ProductionMaterialRequestMgr.vue";
import MaterialPurchaseScheduleMgr from "@/application/view/manager/MaterialPurchaseScheduleMgr.vue";
import MaterialTransferScheduleMgr from "@/application/view/manager/MaterialTransferScheduleMgr.vue";
import MaterialRequestMgr from "@/application/view/manager/MaterialRequestMgr.vue";
import MaterialPurchaseContractMgr from "@/application/view/manager/MaterialPurchaseContractMgr.vue";
import DeptMgr from "@/application/view/manager/DeptMgr.vue";
import RoleMgr from "@/application/view/manager/RoleMgr.vue";
import PurchasePositionMgr from "@/application/view/manager/PurchasePositionMgr.vue";
import PurchaseRoleAuthMgr from "@/application/view/manager/PurchaseRoleAuthMgr.vue";
import MaterialStockMgr from "@/application/view/manager/MaterialStockMgr.vue";
import GarmentStockMgr from "@/application/view/manager/GarmentStockMgr.vue";
import SampleGarmentStockMgr from "@/application/view/manager/SampleGarmentStockMgr.vue";
import MaterialPurchaseOrderMgr from "@/application/view/manager/MaterialPurchaseOrderMgr.vue";
import ProductionSettlementMgr from "@/application/view/manager/ProductionSettlementMgr.vue";
import LogisticsBillRequestMgr from "@/application/view/manager/LogisticsBillRequestMgr.vue";
import OtherFeeMgr from "@/application/view/manager/OtherFeeMgr.vue";
import PurchaseApprovalMgr from "@/application/view/manager/PurchaseApprovalMgr.vue";
import BulkShipmentMgr from "@/application/view/manager/BulkShipmentMgr.vue";
import DeliveryBookingMgr from "@/application/view/manager/DeliveryBookingMgr.vue";
import DeliveryRequestMgr from "@/application/view/manager/DeliveryRequestMgr.vue";
import MaterialPurchaseReceiptMgr from "@/application/view/manager/MaterialPurchaseReceiptMgr.vue";
import MaterialTypeMgr from "@/application/view/manager/MaterialTypeMgr.vue";
import MaterialSampleOrderMgr from "@/application/view/manager/MaterialSampleOrderMgr.vue";
import MaterialDevOrderMgr from "@/application/view/manager/MaterialDevOrderMgr.vue";
import MaterialRegisterOrderMgr from "@/application/view/manager/MaterialRegisterOrderMgr.vue";
import SampleOrderMgr from "@/application/view/manager/SampleOrderMgr.vue";
import SampleUsageMgr from "@/application/view/manager/SampleUsageMgr.vue";
import SampleProductionScheduleMgr from "@/application/view/manager/SampleProductionScheduleMgr.vue";
import BulkTechnicMgr from "@/application/view/manager/BulkTechnicMgr.vue";
import OrderTrackingOverview from "@/application/view/analysis/OrderTrackingOverview.vue";
import ProcurementOverview from "@/application/view/analysis/ProcurementOverview.vue";
import ProductionOverview from "@/application/view/analysis/ProductionOverview.vue";
import ShipmentOverview from "@/application/view/analysis/ShipmentOverview.vue";
import CostOverview from "@/application/view/analysis/CostOverview.vue";

import StockTransferOrderMgr from "@/application/view/manager/StockTransferOrderMgr.vue";
import SasNptsEmlMgr from "@/application/view/manager/SasNptsEmlMgr.vue";
import SasInvtHeadMgr from "@/application/view/manager/SasInvtHeadMgr.vue";
import StockCollateOrderMgr from "@/application/view/manager/StockCollateOrderMgr.vue";
import InvoiceMgr from "@/application/view/manager/InvoiceMgr.vue";
import InvoiceMatchRequestMgr from "@/application/view/manager/InvoiceMatchRequestMgr.vue";
import MaterialInboundLedgerMgr from "@/application/view/manager/MaterialInboundLedgerMgr.vue";
import MaterialIntercompanyLedgerMgr from "@/application/view/manager/MaterialIntercompanyLedgerMgr.vue";
import BulkShipmentCostMgr from "@/application/view/manager/BulkShipmentCostMgr.vue";
import BulkShipmentCostSummaryMgr from "@/application/view/manager/BulkShipmentCostSummaryMgr.vue";
import PaymentRequestMgr from "@/application/view/manager/PaymentRequestMgr.vue";
import GarmentInvoiceCounterpartMgr from "@/application/view/manager/GarmentInvoiceCounterpartMgr.vue";
import GarmentInvoiceCounterpartEdit from "@/application/view/domain/financial/GarmentInvoiceCounterpartEdit.vue";
import ExchangeRateMgr from "@/application/view/manager/ExchangeRateMgr.vue";
import MonthlyTaxRateMgr from "@/application/view/manager/MonthlyTaxRateMgr.vue";
import DeclarationElementMgr from "@/application/view/manager/DeclarationElementMgr.vue";
import ProfitRateMgr from "@/application/view/manager/ProfitRateMgr.vue";

export default createApplication({
  useAuth: import.meta.env.PROD,
  noDevMenu: import.meta.env.PROD || false,
  home: Analysis,
  notFound: NotFound,
  menus: [
    {
      label: "基础",
      icon: markRaw(Setting),
      children: [
        {label: "组织架构", name: SystemPages.dept_mgr, path: "/DeptMgr", component: DeptMgr},
        {label: "角色", name: SystemPages.role_mgr, path: "/RoleMgr", component: RoleMgr},
        {label: "采购岗位", name: SystemPages.purchase_position_mgr, path: "/PurchasePositionMgr", component: PurchasePositionMgr},
        {label: "采购岗位授权", name: SystemPages.purchase_position_auth_mgr, path: "/PurchaseRoleAuthMgr", component: PurchaseRoleAuthMgr},
        {label: "客户", name: SystemPages.customer_mgr, path: "/CustomerMgr", component: CustomerMgr},
        {label: "供应商", name: SystemPages.supplier_mgr, path: "/SupplierMgr", component: SupplierMgr},
        {label: "加工厂", name: SystemPages.factory_mgr, path: "/FactoryMgr", component: FactoryMgr},
        {label: "货代公司", name: SystemPages.forwarder_mgr, path: "/ForwarderMgr", component: ForwarderMgr},
        {label: "仓库", name: SystemPages.warehouse_mgr, path: "/WarehouseMgr", component: WarehouseMgr},
        {label: "三方公司", name: SystemPages.third_company_mgr, path: "/ThirdCompanyMgr", component: ThirdCompanyMgr},
        {label: "公司抬头", name: SystemPages.company_mgr, path: "/CompanyMgr", component: CompanyMgr},
        {label: "条款", name: SystemPages.clause_mgr, path: "/ClauseMgr", component: ClauseMgr},
        {label: "汇率", name: SystemPages.exchange_rate_mgr, path: "/ExchangeRateMgr", component: ExchangeRateMgr, icon: markRaw(Coin)},
        {label: "税率", name: SystemPages.monthly_tax_rate_mgr, path: "/MonthlyTaxRateMgr", component: MonthlyTaxRateMgr},
        {label: "业务字典", name: SystemPages.biz_dict_mgr, path: "/BizDictMgr", component: BizDictMgr},
        {label: "系统文件", name: SystemPages.file_mgr, path: "/SysFileMgr", component: SysFileMgr},
      ]
    },
    {
      label: "物料",
      icon: markRaw(HomeFilled),
      children: [
        {label: "物料分类", name: SystemPages.material_type_mgr, path: "/MaterialTypeMgr", component: MaterialTypeMgr},
        {label: "物料档案", name: SystemPages.material_mgr, path: "/MaterialMgr", component: MaterialMgr},
        {label: "物料登记", name: SystemPages.material_register_order_mgr, path: "/MaterialRegisterOrderMgr", component: MaterialRegisterOrderMgr},
        {label: "物料变更", name: 'MATERIAL_UPDATE', path: "/MATERIAL_UPDATE", isDeveloping: true},
        {label: "物料调放样", name: SystemPages.material_sample_order_mgr, path: "/MaterialSampleOrderMgr", component: MaterialSampleOrderMgr},
        {label: "物料开发单", name: SystemPages.material_dev_order_mgr, path: "/MaterialDevOrderMgr", component: MaterialDevOrderMgr}
      ]
    },

    {
      label: "开发",
      icon: markRaw(Tools),
      children: [
        {label: "款式", name: SystemPages.style_mgr, path: "/StyleMgr", component: StyleMgr},
        {label: "打样单", name: SystemPages.sample_order_mgr, path: "/SampleOrderMgr", component: SampleOrderMgr},
        {label: "打样排产", name: SystemPages.sample_schedule_mgr, path: "/SampleProductionScheduleMgr", component: SampleProductionScheduleMgr},
        {label: "样衣领用", name: SystemPages.sample_usage_mgr, path: "/SampleUsageMgr", component: SampleUsageMgr},
      ]
    },
    {
      label: "大货",
      icon: markRaw(Tickets),
      children: [
        {label: "大货报价", name: SystemPages.bulk_quotation_mgr, path: "/BulkQuotationMgr", component: BulkQuotationMgr},
        {label: "大货订单", name: SystemPages.bulk_order_mgr, path: "/BulkOrderMgr", component: BulkOrderMgr},
        {label: "大货预算", name: SystemPages.bulk_budget_mgr, path: "/BulkBudgetMgr", component: BulkBudgetMgr},
        {label: "大货用料", name: SystemPages.bulk_bom_mgr, path: "/BulkBomMgr", component: BulkBomMgr},
        {label: "随单物料", name: SystemPages.vas_bom_mgr, path: "/VasBomMgr", component: VasBomMgr},
        // {label: "大货工艺", name: SystemPages.bulk_technic_mgr, path: "/BulkTechnicMgr", component: BulkTechnicMgr},
        {label: "出货管理", name: SystemPages.bulk_shipment_mgr, path: "/BulkShipmentMgr", component: BulkShipmentMgr},
      ]
    },
    {
      label: "生产",
      icon: markRaw(Operation),
      children: [
        {label: "生产管理", name: SystemPages.production_schedule_mgr, path: "/ProductionScheduleMgr", component: ProductionScheduleMgr},
        {label: "用料管理", name: SystemPages.production_material_request_mgr, path: "/ProductionMaterialRequestMgr", component: ProductionMaterialRequestMgr},
        {label: "生产日报", name: SystemPages.production_report, path: "/ProductionReportMgr", component: ProductionReportMgr},
        {label: "加工合同", name: SystemPages.production_contract_mgr, path: "/ProductionContractMgr", component: ProductionContractMgr},
        {label: "生产核料", name: SystemPages.production_material_return_mgr, path: "/ProductionMaterialReturnMgr", component: ProductionMaterialReturnMgr},
        {label: "调厂申请", name: SystemPages.production_transfer_mgr, path: "/ProductionTransferMgr", component: ProductionTransferMgr},
      ]
    },
    {
      label: "采购",
      icon: markRaw(ShoppingCart),
      children: [
        {label: "备料采购", name: SystemPages.material_purchase_order_mgr, path: "/MaterialPurchaseOrderMgr", component: MaterialPurchaseOrderMgr},
        {label: "大货采购", name: SystemPages.material_request_mgr, path: "/MaterialRequestMgr", component: MaterialRequestMgr},
        {label: "采购跟踪", name: SystemPages.material_purchase_schedule_mgr, path: "/MaterialPurchaseScheduleMgr", component: MaterialPurchaseScheduleMgr},
        {label: "采购合同", name: SystemPages.purchase_contract_mgr, path: "/MaterialPurchaseContractMgr", component: MaterialPurchaseContractMgr},
        {label: "采购收料", name: SystemPages.material_receipt_mgr, path: "/MaterialPurchaseReceiptMgr", component: MaterialPurchaseReceiptMgr},
      ]
    },
    {
      label: "船务",
      icon: markRaw(Ship),
      children: [
        {label: "出运委托", name: SystemPages.delivery_request_mgr, path: "/DeliveryRequestMgr", component: DeliveryRequestMgr},
        {label: "出运订舱", name: SystemPages.delivery_booking_mgr, path: "/DeliveryBookingMgr", component: DeliveryBookingMgr},
        {label: "申报要素", name: SystemPages.declaration_element_mgr, path: "/DeclarationElementMgr", component: DeclarationElementMgr},
        {label: "清关委托", name: SystemPages.delivery_plan_mgr, path: "/DeliveryPlanMgr", isDeveloping: true},
        {label: "加贸手册", name: SystemPages.sas_npts_eml_mgr, path: "/SasNptsEmlMgr", component: SasNptsEmlMgr},
        {label: "核注清单", name: SystemPages.sas_invt_head_mgr, path: "/SasInvtHeadMgr", component: SasInvtHeadMgr},
      ]
    },
    {
      label: "库存",
      icon: markRaw(House),
      children: [
        {label: "物料库存", name: SystemPages.material_stock_mgr, path: "/MaterialStockMgr", component: MaterialStockMgr},
        {label: "成衣库存", name: SystemPages.garment_stock_mgr, path: "/GarmentStock", component: GarmentStockMgr},
        {label: "样衣库存", name: SystemPages.sample_garment_stock_mgr, path: "/SampleGarmentStock", component: SampleGarmentStockMgr},
        {label: "调拨跟踪", name: SystemPages.material_transfer_schedule_mgr, path: "/MaterialTransferScheduleMgr", component: MaterialTransferScheduleMgr},
        {label: "库存调拨", name: SystemPages.stock_transfer_order_mgr, path: "/StockTransferOrder", component: StockTransferOrderMgr},
        {label: "库存盘点", name: SystemPages.stock_collate_order_mgr, path: "/StockCollateOrder", component: StockCollateOrderMgr},
      ]
    },
    {
      label: "财务",
      icon: markRaw(CreditCard),
      children: [
        {label: "采购费结算", name: SystemPages.material_purchase_settlement_mgr, path: "/MaterialPurchaseSettlementMgr", component: MaterialPurchaseSettlementMgr},
        {label: "加工费结算", name: SystemPages.production_settlement_mgr, path: "/ProductionSettlementMgr", component: ProductionSettlementMgr},
        {label: "船务费结算", name: SystemPages.delivery_booking_settlement_mgr, path: "/DeliveryBookingSettlementMgr", component: DeliveryBookingSettlementMgr},
        {label: "成本率", name: SystemPages.profit_rate_mgr, path: "/ProfitRateMgr", component: ProfitRateMgr},
        {label: "物料台账", name: SystemPages.material_inbound_ledger_mgr, path: "/MaterialInboundLedgerMgr", component: MaterialInboundLedgerMgr},
        {label: "跨公司台账", name: SystemPages.material_intercompany_ledger_mgr, path: "/MaterialIntercompanyLedgerMgr", component: MaterialIntercompanyLedgerMgr},
        {label: "走货成本单", name: SystemPages.bulk_shipment_cost_mgr, path: "/BulkShipmentCostMgr", component: BulkShipmentCostMgr},
        {label: "成本统计报表", name: SystemPages.bulk_shipment_cost_summary_mgr, path: "/BulkShipmentCostSummaryMgr", component: BulkShipmentCostSummaryMgr},
        {label: "物流账单", name: SystemPages.logistics_bill_request_mgr, path: "/LogisticsBillRequestMgr", component: LogisticsBillRequestMgr},
        {label: "费用登记", name: SystemPages.other_fee_mgr, path: "/OtherFeeMgr", component: OtherFeeMgr},
        {label: "发票单据", name: SystemPages.invoice_mgr, path: "/InvoiceMgr", component: InvoiceMgr},
        {label: "发票登记", name: SystemPages.invoice_match_request_mgr, path: "/InvoiceMatchRequestMgr", component: InvoiceMatchRequestMgr},
        {label: "付款申请", name: SystemPages.payment_request_mgr, path: "/PaymentRequestMgr", component: PaymentRequestMgr},
        {label: "成衣发票对开", name: SystemPages.garment_invoice_counterpart_mgr, path: "/GarmentInvoiceCounterpartMgr", component: GarmentInvoiceCounterpartMgr, detailPath: "/GarmentInvoiceCounterpartEdit", detailComponent: GarmentInvoiceCounterpartEdit},
        {label: "付款执行", name: SystemPages.payment_execution_mgr, path: "/PaymentExecution", isDeveloping: true},
        {label: "财务决算", name: SystemPages.financial_settlement_mgr, path: "/FinancialSettlement", isDeveloping: true},
      ]
    },

    {
      label: "经营",
      icon: markRaw(DataLine),
      children: [
        {label: "出运险管理", name: SystemPages.shipping_insurance_mgr, path: "/ShippingInsurance", isDeveloping: true},
        {label: "经营报表", name: SystemPages.business_report, path: "/BusinessReport", isDeveloping: true},
      ]
    },
    {
      label: "审批",
      icon: markRaw(Stamp),
      children: [
        {label: "采购审批", name: SystemPages.purchase_approval_mgr, path: "/PurchaseApprovalMgr", component: PurchaseApprovalMgr},
      ]
    },
    {
      label: "实验功能",
      icon: markRaw(CollectionTag),
      children: [
        {label: "经营分析", name: SystemPages.business_analysis, path: "/BusinessAnalysis", component: Analysis},
        {label: "在手跟单一览", name: SystemPages.order_tracking_overview, path: "/OrderTrackingOverview", component: OrderTrackingOverview},
        {label: "在手采购一览", name: SystemPages.procurement_overview, path: "/ProcurementOverview", component: ProcurementOverview},
        {label: "生产一览", name: SystemPages.production_overview, path: "/ProductionOverview", component: ProductionOverview},
        {label: "在手出运一览", name: SystemPages.shipment_overview, path: "/ShipmentOverview", component: ShipmentOverview},
        {label: "费用情况一览", name: SystemPages.cost_overview, path: "/CostOverview", component: CostOverview},
      ]
    },
  ]
})
