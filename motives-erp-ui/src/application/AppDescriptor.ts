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
import TariffSettlementMgr from "@/application/view/manager/TariffSettlementMgr.vue";
import NotFound from "@/application/page/NotFound.vue";
import ProductionContractMgr from "@/application/view/manager/ProductionContractMgr.vue";
import ProductionReportMgr from "@/application/view/manager/ProductionReportMgr.vue";
import ProductionMaterialReturnMgr from "@/application/view/manager/ProductionMaterialReturnMgr.vue";
import ProductionTransferMgr from "@/application/view/manager/ProductionTransferMgr.vue";
import ProductionMaterialRequestMgr from "@/application/view/manager/ProductionMaterialRequestMgr.vue";
import PurchaseScheduleMgr from "@/application/view/manager/PurchaseScheduleMgr.vue";
import MaterialTransferScheduleMgr from "@/application/view/manager/MaterialTransferScheduleMgr.vue";
import MaterialRequestMgr from "@/application/view/manager/MaterialRequestMgr.vue";
import PurchaseOrderMgr from "@/application/view/manager/PurchaseOrderMgr.vue";
import DeptMgr from "@/application/view/manager/DeptMgr.vue";
import SystemGroupMgr from "@/application/view/manager/SystemGroupMgr.vue";
import UserSystemGroupMgr from "@/application/view/manager/UserSystemGroupMgr.vue";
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
import CustomsAcceptanceMgr from "@/application/view/manager/CustomsAcceptanceMgr.vue";
import ShipmentOrderMgr from "@/application/view/manager/ShipmentOrderMgr.vue";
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
        {label: "系统内组织架构", name: SystemPages.system_group_mgr, path: "/SystemGroupMgr", component: SystemGroupMgr},
        {label: "用户组织架构授权", name: SystemPages.user_system_group_mgr, path: "/UserSystemGroupMgr", component: UserSystemGroupMgr},
        {label: "角色", name: SystemPages.role_mgr, path: "/RoleMgr", component: RoleMgr},
        {label: "采购岗位", name: SystemPages.purchase_position_mgr, path: "/PurchasePositionMgr", component: PurchasePositionMgr},
        {label: "采购岗位授权", name: SystemPages.purchase_position_auth_mgr, path: "/PurchaseRoleAuthMgr", component: PurchaseRoleAuthMgr},
        {label: "客户", name: SystemPages.customer_mgr, path: "/CustomerMgr", component: CustomerMgr},
        {label: "供应商", name: SystemPages.supplier_mgr, path: "/SupplierMgr", component: SupplierMgr},
        {label: "加工厂", name: SystemPages.factory_mgr, path: "/FactoryMgr", component: FactoryMgr},
        {label: "货代公司", name: SystemPages.forwarder_mgr, path: "/ForwarderMgr", component: ForwarderMgr},
        {label: "仓库", name: SystemPages.warehouse_mgr, path: "/WarehouseMgr", component: WarehouseMgr},
        {label: "三方公司", name: SystemPages.third_company_mgr, path: "/ThirdCompanyMgr", component: ThirdCompanyMgr},
        {label: "往来账户", name: SystemPages.company_mgr, path: "/CompanyMgr", component: CompanyMgr},
        {label: "条款", name: SystemPages.clause_mgr, path: "/ClauseMgr", component: ClauseMgr},
        {label: "关税税率", name: SystemPages.tariff_rate_mgr, path: "/TariffRateMgr", component: TariffRateMgr},
        {label: "汇率", name: SystemPages.exchange_rate_mgr, path: "/ExchangeRateMgr", component: ExchangeRateMgr, icon: markRaw(Coin)},
        {label: "利润率", name: SystemPages.profit_rate_mgr, path: "/ProfitRateMgr", component: ProfitRateMgr},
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
        {label: "物料开发单", name: SystemPages.material_dev_order_mgr, path: "/MaterialDevOrderMgr", component: MaterialDevOrderMgr}
      ]
    },

    {
      label: "开发",
      icon: markRaw(Tools),
      children: [
        {label: "款式", name: SystemPages.style_mgr, path: "/StyleMgr", component: StyleMgr},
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
        {label: "大货报价", name: SystemPages.bulk_quotation_mgr, path: "/BulkQuotationMgr", component: BulkQuotationMgr},
        {label: "大货订单", name: SystemPages.bulk_order_mgr, path: "/BulkOrderMgr", component: BulkOrderMgr},
        {label: "大货预算", name: SystemPages.bulk_budget_mgr, path: "/BulkBudgetMgr", component: BulkBudgetMgr},
        {label: "物料清单", name: SystemPages.bulk_bom_mgr, path: "/BulkBomMgr", component: BulkBomMgr},
        {label: "随单物料", name: SystemPages.vas_bom_mgr, path: "/VasBomMgr", component: VasBomMgr},
        // {label: "大货工艺", name: SystemPages.bulk_technic_mgr, path: "/BulkTechnicMgr", component: BulkTechnicMgr},
        {label: "出货管理", name: SystemPages.bulk_shipment_mgr, path: "/BulkShipmentMgr", component: BulkShipmentMgr},
      ]
    },
    {
      label: "生产",
      icon: markRaw(Operation),
      children: [
        {label: "排产管理", name: SystemPages.production_schedule_mgr, path: "/ProductionScheduleMgr", component: ProductionScheduleMgr},
        {label: "用料跟踪", name: SystemPages.production_material_request_mgr, path: "/ProductionMaterialRequestMgr", component: ProductionMaterialRequestMgr},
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
        {label: "采购申请", name: SystemPages.purchase_request_mgr, path: "/PurchaseRequestMgr", component: PurchaseRequestMgr},
        {label: "调放样申请", name: SystemPages.purchase_sample_application_mgr, path: "/PurchaseSampleApplicationMgr", component: PurchaseSampleApplicationMgr},
        {label: "采购规划", name: SystemPages.material_request_mgr, path: "/MaterialRequestMgr", component: MaterialRequestMgr},
        {label: "采购跟踪", name: SystemPages.material_purchase_schedule_mgr, path: "/PurchaseScheduleMgr", component: PurchaseScheduleMgr},
        {label: "采购下单", name: SystemPages.purchase_contract_mgr, path: "/PurchaseOrderMgr", component: PurchaseOrderMgr},
        {label: "采购收料", name: SystemPages.material_receipt_mgr, path: "/MaterialReceiptMgr", component: MaterialReceiptMgr},
        {label: "收料跟踪", name: SystemPages.material_batch_query_mgr, path: "/MaterialBatchMgr", component: MaterialBatchMgr},
      ]
    },
    {
      label: "船务",
      icon: markRaw(Ship),
      children: [
        {label: "出运委托", name: SystemPages.shipment_order_mgr, path: "/ShipmentOrderMgr", component: ShipmentOrderMgr},
        {label: "物流受理", name: SystemPages.logistics_acceptance_mgr, path: "/LogisticsAcceptanceMgr", component: LogisticsAcceptanceMgr},
        {label: "关务受理", name: SystemPages.customs_acceptance_mgr, path: "/CustomsAcceptanceMgr", component: CustomsAcceptanceMgr},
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
        {label: "样衣入库", name: SystemPages.sample_garment_inbound_mgr, path: "/SampleGarmentInboundMgr", component: SampleGarmentInboundMgr},
        {label: "样衣出库", name: SystemPages.sample_garment_outbound_mgr, path: "/SampleGarmentOutboundMgr", component: SampleGarmentOutboundMgr},
        {label: "样衣借出", name: SystemPages.sample_garment_borrow_mgr, path: "/SampleGarmentBorrowMgr", component: SampleGarmentBorrowMgr},
        {label: "调拨跟踪", name: SystemPages.material_transfer_schedule_mgr, path: "/MaterialTransferScheduleMgr", component: MaterialTransferScheduleMgr},
        {label: "库存调拨", name: SystemPages.stock_transfer_order_mgr, path: "/StockTransferOrder", component: StockTransferOrderMgr},
        {label: "库存盘点", name: SystemPages.stock_collate_order_mgr, path: "/StockCollateOrder", component: StockCollateOrderMgr},
      ]
    },
    {
      label: "财务",
      icon: markRaw(CreditCard),
      children: [
        {label: "采购费结算", name: SystemPages.purchase_settlement_mgr, path: "/PurchaseSettlementMgr", component: PurchaseSettlementMgr},
        {label: "加工费结算", name: SystemPages.production_settlement_mgr, path: "/ProductionSettlementMgr", component: ProductionSettlementMgr},
        {label: "物流结算", name: SystemPages.logistics_settlement_mgr, path: "/LogisticsSettlementMgr", component: LogisticsSettlementMgr},
        {label: "关税结算", name: SystemPages.tariff_settlement_mgr, path: "/TariffSettlementMgr", component: TariffSettlementMgr},
        {label: "物料台账", name: SystemPages.material_inbound_ledger_mgr, path: "/MaterialInboundLedgerMgr", component: MaterialInboundLedgerMgr},
        {label: "跨公司台账", name: SystemPages.material_intercompany_ledger_mgr, path: "/MaterialIntercompanyLedgerMgr", component: MaterialIntercompanyLedgerMgr},
        {label: "走货成本单", name: SystemPages.bulk_shipment_cost_mgr, path: "/BulkCostMgr", component: BulkCostMgr},
        {label: "财务成本表", name: SystemPages.financial_cost_report, path: "/FinancialCostReport", component: FinancialCostReport},
        {label: "国内走货成本报表", name: SystemPages.domestic_shipment_cost_report, path: "/DomesticShipmentCostReport", component: DomesticShipmentCostReport},
        {label: "国外走货成本报表", name: SystemPages.overseas_shipment_cost_report, path: "/OverseasShipmentCostReport", component: OverseasShipmentCostReport},
        {label: "阿米巴成本报表", name: SystemPages.amoeba_consolidated_cost_report, path: "/AmoebaConsolidatedCostReport", component: AmoebaConsolidatedCostReport},
        {label: "物流账单", name: SystemPages.logistics_bill_request_mgr, path: "/LogisticsBillRequestMgr", component: LogisticsBillRequestMgr},
        {label: "费用登记", name: SystemPages.other_fee_mgr, path: "/OtherFeeMgr", component: OtherFeeMgr},
        {label: "发票单据", name: SystemPages.invoice_mgr, path: "/InvoiceMgr", component: InvoiceMgr},
        {label: "发票登记", name: SystemPages.invoice_match_request_mgr, path: "/InvoiceMatchRequestMgr", component: InvoiceMatchRequestMgr},
        {label: "付款申请", name: SystemPages.payment_request_mgr, path: "/PaymentRequestMgr", component: PaymentRequestMgr},
        {label: "成衣发票对开", name: SystemPages.garment_invoice_counterpart_mgr, path: "/GarmentInvoiceCounterpartMgr", component: GarmentInvoiceCounterpartMgr},

      ]
    },


    {
      label: "报表",
      icon: markRaw(DataAnalysis),
      children: [
        {label: "采购检测费统计表", name: SystemPages.purchase_testing_fee_report, path: "/PurchaseTestingFeeReport", component: PurchaseTestingFeeReport},
      ]
    },

    {
      label: "审批",
      icon: markRaw(Stamp),
      children: [
        {label: "采购审批", name: SystemPages.purchase_approval_mgr, path: "/PurchaseApprovalMgr", component: PurchaseApprovalMgr},
        {label: "加工合同审批", name: SystemPages.production_approval_mgr, path: "/ProductionApprovalMgr", component: ProductionApprovalMgr},
        {label: "报价单审批", name: SystemPages.quotation_approval_mgr, path: "/QuotationApprovalMgr", component: QuotationApprovalMgr},
        {label: "大货预算审批", name: SystemPages.budget_approval_mgr, path: "/BudgetApprovalMgr", component: BudgetApprovalMgr},
        {label: "采购收料审批", name: SystemPages.receipt_approval_mgr, path: "/ReceiptApprovalMgr", component: ReceiptApprovalMgr},
        {label: "付款申请审批", name: SystemPages.payment_approval_mgr, path: "/PaymentApprovalMgr", component: PaymentApprovalMgr},
        {label: "走货成本单审批", name: SystemPages.cost_approval_mgr, path: "/CostApprovalMgr", component: CostApprovalMgr},
      ]
    },

  ]
})
