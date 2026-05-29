import {markRaw} from "vue";
import {Coin, CreditCard, HomeFilled, House, Operation, Setting, Ship, ShoppingCart, Stamp, Tickets, Tools, DataAnalysis} from "@element-plus/icons-vue";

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
import PurchaseSettlementMgr from "@/application/view/manager/PurchaseSettlementMgr.vue";
import LogisticsSettlementMgr from "@/application/view/manager/LogisticsSettlementMgr.vue";
import NotFound from "@/application/page/NotFound.vue";
import ProductionContractMgr from "@/application/view/manager/ProductionContractMgr.vue";
import ProductionReportMgr from "@/application/view/manager/ProductionReportMgr.vue";
import ProductionMaterialReturnMgr from "@/application/view/manager/ProductionMaterialReturnMgr.vue";
import ProductionMaterialRequestMgr from "@/application/view/manager/ProductionMaterialRequestMgr.vue";
import PurchaseScheduleMgr from "@/application/view/manager/PurchaseScheduleMgr.vue";
import MaterialTransferScheduleMgr from "@/application/view/manager/MaterialTransferScheduleMgr.vue";
import MaterialRequestMgr from "@/application/view/manager/MaterialRequestMgr.vue";
import PurchaseOrderMgr from "@/application/view/manager/PurchaseOrderMgr.vue";
import DeptMgr from "@/application/view/manager/DeptMgr.vue";
import RoleMgr from "@/application/view/manager/RoleMgr.vue";
import PurchasePositionMgr from "@/application/view/manager/PurchasePositionMgr.vue";
import PurchaseRoleAuthMgr from "@/application/view/manager/PurchaseRoleAuthMgr.vue";
import MaterialStockMgr from "@/application/view/manager/MaterialStockMgr.vue";
import GarmentStockMgr from "@/application/view/manager/GarmentStockMgr.vue";
import SampleGarmentStockMgr from "@/application/view/manager/SampleGarmentStockMgr.vue";
import SampleGarmentInboundMgr from "@/application/view/manager/SampleGarmentInboundMgr.vue";
import SampleGarmentOutboundMgr from "@/application/view/manager/SampleGarmentOutboundMgr.vue";
import SampleGarmentBorrowMgr from "@/application/view/manager/SampleGarmentBorrowMgr.vue";
import PurchaseRequestMgr from "@/application/view/manager/PurchaseRequestMgr.vue";
import ProductionSettlementMgr from "@/application/view/manager/ProductionSettlementMgr.vue";
import LogisticsBillRequestMgr from "@/application/view/manager/LogisticsBillRequestMgr.vue";
import OtherFeeMgr from "@/application/view/manager/OtherFeeMgr.vue";
import PurchaseApprovalMgr from "@/application/view/manager/PurchaseApprovalMgr.vue";
import ProductionApprovalMgr from "@/application/view/manager/ProductionApprovalMgr.vue";
import QuotationApprovalMgr from "@/application/view/manager/QuotationApprovalMgr.vue";
import BudgetApprovalMgr from "@/application/view/manager/BudgetApprovalMgr.vue";
import ReceiptApprovalMgr from "@/application/view/manager/ReceiptApprovalMgr.vue";
import PaymentApprovalMgr from "@/application/view/manager/PaymentApprovalMgr.vue";
import CostApprovalMgr from "@/application/view/manager/CostApprovalMgr.vue";
import BulkShipmentMgr from "@/application/view/manager/BulkShipmentMgr.vue";
import LogisticsAcceptanceMgr from "@/application/view/manager/LogisticsAcceptanceMgr.vue";
import ExportOrderMgr from "@/application/view/manager/ExportOrderMgr.vue";
import ShipmentOrderMgr from "@/application/view/manager/ShipmentOrderMgr.vue";
import ShipmentBookingMgr from "@/application/view/manager/ShipmentBookingMgr.vue";
import ShipmentBookingEdit from "@/application/view/domain/delivery/ShipmentBookingEdit.vue";
import MaterialReceiptMgr from "@/application/view/manager/MaterialReceiptMgr.vue";
import MaterialBatchMgr from "@/application/view/manager/MaterialBatchMgr.vue";
import MaterialTypeMgr from "@/application/view/manager/MaterialTypeMgr.vue";
import MaterialDevOrderMgr from "@/application/view/manager/MaterialDevOrderMgr.vue";
import MaterialRegisterOrderMgr from "@/application/view/manager/MaterialRegisterOrderMgr.vue";
import StockTransferOrderMgr from "@/application/view/manager/StockTransferOrderMgr.vue";
import SasNptsEmlMgr from "@/application/view/manager/SasNptsEmlMgr.vue";
import SasInvtHeadMgr from "@/application/view/manager/SasInvtHeadMgr.vue";
import StockCollateOrderMgr from "@/application/view/manager/StockCollateOrderMgr.vue";
import InvoiceMgr from "@/application/view/manager/InvoiceMgr.vue";
import InvoiceMatchRequestMgr from "@/application/view/manager/InvoiceMatchRequestMgr.vue";
import MaterialInboundLedgerMgr from "@/application/view/manager/MaterialInboundLedgerMgr.vue";
import MaterialIntercompanyLedgerMgr from "@/application/view/manager/MaterialIntercompanyLedgerMgr.vue";
import BulkCostMgr from "@/application/view/manager/BulkCostMgr.vue";
import FinancialCostReport from "@/application/view/manager/FinancialCostReport.vue";
import DomesticShipmentCostReport from "@/application/view/manager/DomesticShipmentCostReport.vue";
import OverseasShipmentCostReport from "@/application/view/manager/OverseasShipmentCostReport.vue";
import AmoebaConsolidatedCostReport from "@/application/view/manager/AmoebaConsolidatedCostReport.vue";
import PaymentRequestMgr from "@/application/view/manager/PaymentRequestMgr.vue";
import GarmentInvoiceCounterpartMgr from "@/application/view/manager/GarmentInvoiceCounterpartMgr.vue";
import ExchangeRateMgr from "@/application/view/manager/ExchangeRateMgr.vue";
import ProfitRateMgr from "@/application/view/manager/ProfitRateMgr.vue";
import PurchaseTestingFeeReport from "@/application/view/manager/PurchaseTestingFeeReport.vue";
import TariffRateMgr from "@/application/view/manager/TariffRateMgr.vue";
import PurchaseSampleApplicationMgr from "@/application/view/manager/PurchaseSampleApplicationMgr.vue";
import permissions from '@/application/common/permissions.ts';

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
        {label: "组织架构", name: SystemPages.dept_mgr, component: DeptMgr},
        {label: "角色", name: SystemPages.role_mgr, component: RoleMgr},
        {label: "采购岗位", name: SystemPages.purchase_position_mgr, component: PurchasePositionMgr},
        {label: "采购岗位授权", name: SystemPages.purchase_position_auth_mgr, component: PurchaseRoleAuthMgr},
        {label: "客户", name: SystemPages.customer_mgr, component: CustomerMgr},
        {label: "供应商", name: SystemPages.supplier_mgr, component: SupplierMgr},
        {label: "加工厂", name: SystemPages.factory_mgr, component: FactoryMgr},
        {label: "货代公司", name: SystemPages.forwarder_mgr, component: ForwarderMgr},
        {label: "仓库", name: SystemPages.warehouse_mgr, component: WarehouseMgr},
        {label: "三方公司", name: SystemPages.third_company_mgr, component: ThirdCompanyMgr},
        {label: "往来账户", name: SystemPages.company_mgr, component: CompanyMgr},
        {label: "条款", name: SystemPages.clause_mgr, component: ClauseMgr},
        {label: "关税税率", name: SystemPages.tariff_rate_mgr, component: TariffRateMgr},
        {label: "汇率", name: SystemPages.exchange_rate_mgr, component: ExchangeRateMgr, icon: markRaw(Coin)},
        {label: "利润率", name: SystemPages.profit_rate_mgr, component: ProfitRateMgr},
        {label: "业务字典", name: SystemPages.biz_dict_mgr, component: BizDictMgr},
        {label: "系统文件", name: SystemPages.file_mgr, component: SysFileMgr},
      ]
    },
    {
      label: "物料",
      icon: markRaw(HomeFilled),
      children: [
        {label: "物料分类", name: SystemPages.material_type_mgr, component: MaterialTypeMgr},
        {label: "物料档案", name: SystemPages.material_mgr, component: MaterialMgr},
        {label: "物料登记", name: SystemPages.material_register_order_mgr, component: MaterialRegisterOrderMgr},
        {label: "物料开发单", name: SystemPages.material_dev_order_mgr, component: MaterialDevOrderMgr}
      ]
    },

    {
      label: "开发",
      icon: markRaw(Tools),
      children: [
        {label: "款式", name: SystemPages.style_mgr, component: StyleMgr},
        // {label: "打样单", name: SystemPages.sample_order_mgr, path: "/SampleOrderMgr", component: SampleOrderMgr},
        // {label: "样料采购单", name: SystemPages.sample_material_request_mgr, path: "/SampleMaterialRequestMgr", component: SampleMaterialRequestMgr},
        // {label: "打样排产", name: SystemPages.sample_schedule_mgr, path: "/SampleProductionScheduleMgr", component: SampleProductionScheduleMgr},
        // {label: "样衣领用", name: SystemPages.sample_usage_mgr, path: "/SampleUsageMgr", component: SampleUsageMgr},
      ]
    },
    {
      label: "大货",
      icon: markRaw(Tickets),
      children: [
        {label: "大货报价", name: SystemPages.bulk_quotation_mgr, component: BulkQuotationMgr,permission: permissions.bulkOrder},
        {label: "大货订单", name: SystemPages.bulk_order_mgr, component: BulkOrderMgr},
        {label: "大货预算", name: SystemPages.bulk_budget_mgr, component: BulkBudgetMgr},
        {label: "物料清单", name: SystemPages.bulk_bom_mgr, component: BulkBomMgr},
        {label: "随单物料", name: SystemPages.vas_bom_mgr, component: VasBomMgr},
        // {label: "大货工艺", name: SystemPages.bulk_technic_mgr, path: "/BulkTechnicMgr", component: BulkTechnicMgr},
        {label: "出货管理", name: SystemPages.bulk_shipment_mgr, component: BulkShipmentMgr},
      ]
    },
    {
      label: "生产",
      icon: markRaw(Operation),
      children: [
        {label: "排产管理", name: SystemPages.production_schedule_mgr, component: ProductionScheduleMgr},
        {label: "用料跟踪", name: SystemPages.production_material_request_mgr, component: ProductionMaterialRequestMgr},
        {label: "生产日报", name: SystemPages.production_report, component: ProductionReportMgr},
        {label: "加工合同", name: SystemPages.production_contract_mgr, component: ProductionContractMgr},
        {label: "生产核料", name: SystemPages.production_material_return_mgr, component: ProductionMaterialReturnMgr},
      ]
    },
    {
      label: "采购",
      icon: markRaw(ShoppingCart),
      children: [
        {label: "采购申请", name: SystemPages.purchase_request_mgr, component: PurchaseRequestMgr},
        {label: "调放样申请", name: SystemPages.purchase_sample_application_mgr, component: PurchaseSampleApplicationMgr},
        {label: "采购规划", name: SystemPages.material_request_mgr, component: MaterialRequestMgr},
        {label: "采购跟踪", name: SystemPages.material_purchase_schedule_mgr, component: PurchaseScheduleMgr},
        {label: "采购下单", name: SystemPages.purchase_contract_mgr, component: PurchaseOrderMgr},
        {label: "采购收料", name: SystemPages.material_receipt_mgr, component: MaterialReceiptMgr},
        {label: "收料跟踪", name: SystemPages.material_batch_query_mgr, component: MaterialBatchMgr},
      ]
    },
    {
      label: "船务",
      icon: markRaw(Ship),
      children: [
        {label: "出货单", name: SystemPages.shipment_order_mgr, component: ShipmentOrderMgr},
        {label: "订舱委托", name: SystemPages.shipment_booking_mgr, component: ShipmentBookingMgr},
        {label: "出口委托", name: SystemPages.export_order_mgr, component: ExportOrderMgr},
        {label: "物流受理", name: SystemPages.logistics_acceptance_mgr, component: LogisticsAcceptanceMgr},
        {label: "加贸手册", name: SystemPages.sas_npts_eml_mgr, component: SasNptsEmlMgr},
        {label: "核注清单", name: SystemPages.sas_invt_head_mgr, component: SasInvtHeadMgr},
      ]
    },
    {
      label: "库存",
      icon: markRaw(House),
      children: [
        {label: "物料库存", name: SystemPages.material_stock_mgr, component: MaterialStockMgr},
        {label: "成衣库存", name: SystemPages.garment_stock_mgr, component: GarmentStockMgr},
        {label: "样衣库存", name: SystemPages.sample_garment_stock_mgr, component: SampleGarmentStockMgr},
        {label: "样衣入库", name: SystemPages.sample_garment_inbound_mgr, component: SampleGarmentInboundMgr},
        {label: "样衣出库", name: SystemPages.sample_garment_outbound_mgr, component: SampleGarmentOutboundMgr},
        {label: "样衣借出", name: SystemPages.sample_garment_borrow_mgr, component: SampleGarmentBorrowMgr},
        {label: "调拨跟踪", name: SystemPages.material_transfer_schedule_mgr, component: MaterialTransferScheduleMgr},
        {label: "库存调拨", name: SystemPages.stock_transfer_order_mgr, component: StockTransferOrderMgr},
        {label: "库存盘点", name: SystemPages.stock_collate_order_mgr, component: StockCollateOrderMgr},
      ]
    },
    {
      label: "财务",
      icon: markRaw(CreditCard),
      children: [
        {label: "采购费结算", name: SystemPages.purchase_settlement_mgr, component: PurchaseSettlementMgr},
        {label: "加工费结算", name: SystemPages.production_settlement_mgr, component: ProductionSettlementMgr},
        {label: "物流结算", name: SystemPages.logistics_settlement_mgr, component: LogisticsSettlementMgr},
        {label: "物料台账", name: SystemPages.material_inbound_ledger_mgr, component: MaterialInboundLedgerMgr},
        {label: "跨公司台账", name: SystemPages.material_intercompany_ledger_mgr, component: MaterialIntercompanyLedgerMgr},
        {label: "走货成本单", name: SystemPages.bulk_shipment_cost_mgr, component: BulkCostMgr},
        {label: "财务成本表", name: SystemPages.financial_cost_report, component: FinancialCostReport},
        {label: "国内走货成本报表", name: SystemPages.domestic_shipment_cost_report, component: DomesticShipmentCostReport},
        {label: "国外走货成本报表", name: SystemPages.overseas_shipment_cost_report, component: OverseasShipmentCostReport},
        {label: "阿米巴成本报表", name: SystemPages.amoeba_consolidated_cost_report, component: AmoebaConsolidatedCostReport},
        {label: "物流账单", name: SystemPages.logistics_bill_request_mgr, component: LogisticsBillRequestMgr},
        {label: "费用登记", name: SystemPages.other_fee_mgr, component: OtherFeeMgr},
        {label: "发票单据", name: SystemPages.invoice_mgr, component: InvoiceMgr},
        {label: "发票登记", name: SystemPages.invoice_match_request_mgr, component: InvoiceMatchRequestMgr},
        {label: "付款申请", name: SystemPages.payment_request_mgr, component: PaymentRequestMgr},
        {label: "成衣发票对开", name: SystemPages.garment_invoice_counterpart_mgr, component: GarmentInvoiceCounterpartMgr},

      ]
    },


    {
      label: "报表",
      icon: markRaw(DataAnalysis),
      children: [
        {label: "采购检测费统计表", name: SystemPages.purchase_testing_fee_report, component: PurchaseTestingFeeReport},
      ]
    },

    {
      label: "审批",
      icon: markRaw(Stamp),
      children: [
        {label: "采购审批", name: SystemPages.purchase_approval_mgr, component: PurchaseApprovalMgr},
        {label: "加工合同审批", name: SystemPages.production_approval_mgr, component: ProductionApprovalMgr},
        {label: "报价单审批", name: SystemPages.quotation_approval_mgr, component: QuotationApprovalMgr},
        {label: "大货预算审批", name: SystemPages.budget_approval_mgr, component: BudgetApprovalMgr},
        {label: "采购收料审批", name: SystemPages.receipt_approval_mgr, component: ReceiptApprovalMgr},
        {label: "付款申请审批", name: SystemPages.payment_approval_mgr, component: PaymentApprovalMgr},
        {label: "走货成本单审批", name: SystemPages.cost_approval_mgr, component: CostApprovalMgr},
      ]
    },

  ]
})
