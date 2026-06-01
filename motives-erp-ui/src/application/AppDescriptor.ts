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
import UserMgr from "@/application/view/manager/UserMgr.vue";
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
import MenuMgr from "@/application/view/manager/MenuMgr.vue";
import CollaboratorAccountMgr from "@/application/view/manager/CollaboratorAccountMgr.vue";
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
        {label: "用户", name: SystemPages.UserMgr, component: UserMgr, permission: permissions.Dept},
        {label: "菜单", name: SystemPages.MenuMgr, component: MenuMgr},
        {label: "部门", name: SystemPages.DeptMgr, component: DeptMgr, permission: permissions.Dept},
        {label: "角色", name: SystemPages.RoleMgr, component: RoleMgr, permission: permissions.Role},
        {label: "采购岗位", name: SystemPages.PurchasePositionMgr, component: PurchasePositionMgr, permission: permissions.PurchasePosition},
        {label: "采购岗位授权", name: SystemPages.PurchaseRoleAuthMgr, component: PurchaseRoleAuthMgr, permission: permissions.PurchaseRoleAuth},
        {label: "客户", name: SystemPages.CustomerMgr, component: CustomerMgr, permission: permissions.Customer},
        {label: "供应商", name: SystemPages.SupplierMgr, component: SupplierMgr, permission: permissions.Supplier},
        {label: "加工厂", name: SystemPages.FactoryMgr, component: FactoryMgr, permission: permissions.Factory},
        {label: "货代公司", name: SystemPages.ForwarderMgr, component: ForwarderMgr, permission: permissions.Forwarder},
        {label: "仓库", name: SystemPages.WarehouseMgr, component: WarehouseMgr, permission: permissions.Warehouse},
        {label: "三方公司", name: SystemPages.ThirdCompanyMgr, component: ThirdCompanyMgr, permission: permissions.ThirdCompany},
        {label: "往来账户", name: SystemPages.CompanyMgr, component: CompanyMgr, permission: permissions.Company},
        {label: "条款", name: SystemPages.ClauseMgr, component: ClauseMgr, permission: permissions.Clause},
        {label: "关税税率", name: SystemPages.TariffRateMgr, component: TariffRateMgr, permission: permissions.TariffRate},
        {label: "汇率", name: SystemPages.ExchangeRateMgr, component: ExchangeRateMgr, permission: permissions.ExchangeRate},
        {label: "利润率", name: SystemPages.ProfitRateMgr, component: ProfitRateMgr, permission: permissions.ProfitRate},
        {label: "业务字典", name: SystemPages.BizDictMgr, component: BizDictMgr, permission: permissions.BizDict},
        {label: "协同账号", name: SystemPages.CollaboratorAccountMgr, component: CollaboratorAccountMgr},
        {label: "系统文件", name: SystemPages.SysFileMgr, component: SysFileMgr, permission: permissions.SysFile},
      ]
    },
    {
      label: "物料",
      icon: markRaw(HomeFilled),
      children: [
        {label: "物料分类", name: SystemPages.MaterialTypeMgr, component: MaterialTypeMgr, permission: permissions.MaterialType},
        {label: "物料档案", name: SystemPages.MaterialMgr, component: MaterialMgr, permission: permissions.Material},
        {label: "物料登记", name: SystemPages.MaterialRegisterOrderMgr, component: MaterialRegisterOrderMgr, permission: permissions.MaterialRegisterOrder},
        {label: "物料开发单", name: SystemPages.MaterialDevOrderMgr, component: MaterialDevOrderMgr, permission: permissions.MaterialDevOrder}
      ]
    },
    {
      label: "业务部",
      icon: markRaw(Tickets),
      children: [
        {label: "款式登记", name: SystemPages.StyleMgr, component: StyleMgr, permission: permissions.Style},
        {label: "大货报价", name: SystemPages.BulkQuotationMgr, component: BulkQuotationMgr, permission: permissions.BulkQuotation},
        {label: "大货订单", name: SystemPages.BulkOrderMgr, component: BulkOrderMgr, permission: permissions.BulkOrder},
        {label: "大货预算", name: SystemPages.BulkBudgetMgr, component: BulkBudgetMgr, permission: permissions.BulkBudget},
        {label: "物料清单", name: SystemPages.BulkBomMgr, component: BulkBomMgr, permission: permissions.BulkBom},
        {label: "随单物料", name: SystemPages.VasBomMgr, component: VasBomMgr, permission: permissions.VasBom},
        {label: "出货管理", name: SystemPages.BulkShipmentMgr, component: BulkShipmentMgr, permission: permissions.BulkShipment},
      ]
    },
    {
      label: "生产",
      icon: markRaw(Operation),
      children: [
        {label: "排产管理", name: SystemPages.ProductionScheduleMgr, component: ProductionScheduleMgr, permission: permissions.ProductionSchedule},
        {label: "用料跟踪", name: SystemPages.ProductionMaterialRequestMgr, component: ProductionMaterialRequestMgr, permission: permissions.ProductionMaterialRequest},
        {label: "生产日报", name: SystemPages.ProductionReportMgr, component: ProductionReportMgr, permission: permissions.ProductionReport},
        {label: "加工合同", name: SystemPages.ProductionContractMgr, component: ProductionContractMgr, permission: permissions.ProductionContract},
        {label: "生产核料", name: SystemPages.ProductionMaterialReturnMgr, component: ProductionMaterialReturnMgr, permission: permissions.ProductionMaterialReturn},
      ]
    },
    {
      label: "采购",
      icon: markRaw(ShoppingCart),
      children: [
        {label: "采购申请", name: SystemPages.PurchaseRequestMgr, component: PurchaseRequestMgr, permission: permissions.PurchaseRequest},
        {label: "调放样申请", name: SystemPages.PurchaseSampleApplicationMgr, component: PurchaseSampleApplicationMgr, permission: permissions.PurchaseSampleApplication},
        {label: "采购规划", name: SystemPages.MaterialRequestMgr, component: MaterialRequestMgr, permission: permissions.MaterialRequest},
        {label: "采购跟踪", name: SystemPages.PurchaseScheduleMgr, component: PurchaseScheduleMgr, permission: permissions.PurchaseSchedule},
        {label: "采购下单", name: SystemPages.PurchaseOrderMgr, component: PurchaseOrderMgr, permission: permissions.PurchaseOrder},
        {label: "采购收料", name: SystemPages.MaterialReceiptMgr, component: MaterialReceiptMgr, permission: permissions.MaterialReceipt},
        {label: "收料跟踪", name: SystemPages.MaterialBatchMgr, component: MaterialBatchMgr, permission: permissions.MaterialBatch},
      ]
    },
    {
      label: "船务",
      icon: markRaw(Ship),
      children: [
        {label: "出货单", name: SystemPages.ShipmentOrderMgr, component: ShipmentOrderMgr, permission: permissions.ShipmentOrder},
        {label: "订舱委托", name: SystemPages.ShipmentBookingMgr, component: ShipmentBookingMgr, permission: permissions.ShipmentBooking},
        {label: "出口委托", name: SystemPages.ExportOrderMgr, component: ExportOrderMgr, permission: permissions.ExportOrder},
        {label: "物流受理", name: SystemPages.LogisticsAcceptanceMgr, component: LogisticsAcceptanceMgr, permission: permissions.LogisticsAcceptance},
        {label: "加贸手册", name: SystemPages.SasNptsEmlMgr, component: SasNptsEmlMgr, permission: permissions.SasNptsEml},
        {label: "核注清单", name: SystemPages.SasInvtHeadMgr, component: SasInvtHeadMgr, permission: permissions.SasInvtHead},
      ]
    },
    {
      label: "库存",
      icon: markRaw(House),
      children: [
        {label: "物料库存", name: SystemPages.MaterialStockMgr, component: MaterialStockMgr, permission: permissions.MaterialStock},
        {label: "成衣库存", name: SystemPages.GarmentStockMgr, component: GarmentStockMgr, permission: permissions.GarmentStock},
        {label: "样衣库存", name: SystemPages.SampleGarmentStockMgr, component: SampleGarmentStockMgr, permission: permissions.SampleGarmentStock},
        {label: "样衣入库", name: SystemPages.SampleGarmentInboundMgr, component: SampleGarmentInboundMgr, permission: permissions.SampleGarmentInbound},
        {label: "样衣出库", name: SystemPages.SampleGarmentOutboundMgr, component: SampleGarmentOutboundMgr, permission: permissions.SampleGarmentOutbound},
        {label: "样衣借出", name: SystemPages.SampleGarmentBorrowMgr, component: SampleGarmentBorrowMgr, permission: permissions.SampleGarmentBorrow},
        {label: "调拨跟踪", name: SystemPages.MaterialTransferScheduleMgr, component: MaterialTransferScheduleMgr, permission: permissions.MaterialTransferSchedule},
        {label: "库存调拨", name: SystemPages.StockTransferOrderMgr, component: StockTransferOrderMgr, permission: permissions.StockTransferOrder},
        {label: "库存盘点", name: SystemPages.StockCollateOrderMgr, component: StockCollateOrderMgr, permission: permissions.StockCollateOrder},
      ]
    },
    {
      label: "财务",
      icon: markRaw(CreditCard),
      children: [
        {label: "采购费结算", name: SystemPages.PurchaseSettlementMgr, component: PurchaseSettlementMgr, permission: permissions.PurchaseSettlement},
        {label: "加工费结算", name: SystemPages.ProductionSettlementMgr, component: ProductionSettlementMgr, permission: permissions.ProductionSettlement},
        {label: "物流结算", name: SystemPages.LogisticsSettlementMgr, component: LogisticsSettlementMgr, permission: permissions.LogisticsSettlement},
        {label: "物料台账", name: SystemPages.MaterialInboundLedgerMgr, component: MaterialInboundLedgerMgr, permission: permissions.MaterialInboundLedger},
        {label: "跨公司台账", name: SystemPages.MaterialIntercompanyLedgerMgr, component: MaterialIntercompanyLedgerMgr, permission: permissions.MaterialIntercompanyLedger},
        {label: "走货成本单", name: SystemPages.BulkCostMgr, component: BulkCostMgr, permission: permissions.BulkCost},
        {label: "财务成本表", name: SystemPages.FinancialCostReport, component: FinancialCostReport, permission: permissions.FinancialCostReport},
        {label: "国内走货成本报表", name: SystemPages.DomesticShipmentCostReport, component: DomesticShipmentCostReport, permission: permissions.DomesticShipmentCostReport},
        {label: "国外走货成本报表", name: SystemPages.OverseasShipmentCostReport, component: OverseasShipmentCostReport, permission: permissions.OverseasShipmentCostReport},
        {label: "阿米巴成本报表", name: SystemPages.AmoebaConsolidatedCostReport, component: AmoebaConsolidatedCostReport, permission: permissions.AmoebaConsolidatedCostReport},
        {label: "物流账单", name: SystemPages.LogisticsBillRequestMgr, component: LogisticsBillRequestMgr, permission: permissions.LogisticsBillRequest},
        {label: "费用登记", name: SystemPages.OtherFeeMgr, component: OtherFeeMgr, permission: permissions.OtherFee},
        {label: "发票单据", name: SystemPages.InvoiceMgr, component: InvoiceMgr, permission: permissions.Invoice},
        {label: "发票登记", name: SystemPages.InvoiceMatchRequestMgr, component: InvoiceMatchRequestMgr, permission: permissions.InvoiceMatchRequest},
        {label: "付款申请", name: SystemPages.PaymentRequestMgr, component: PaymentRequestMgr, permission: permissions.PaymentRequest},
        {label: "成衣发票对开", name: SystemPages.GarmentInvoiceCounterpartMgr, component: GarmentInvoiceCounterpartMgr, permission: permissions.GarmentInvoiceCounterpart},
      ]
    },
    {
      label: "报表",
      icon: markRaw(DataAnalysis),
      children: [
        {label: "采购检测费统计表", name: SystemPages.PurchaseTestingFeeReport, component: PurchaseTestingFeeReport, permission: permissions.PurchaseTestingFeeReport},
      ]
    },
    {
      label: "审批",
      icon: markRaw(Stamp),
      children: [
        {label: "采购审批", name: SystemPages.PurchaseApprovalMgr, component: PurchaseApprovalMgr, permission: permissions.PurchaseApproval},
        {label: "加工合同审批", name: SystemPages.ProductionApprovalMgr, component: ProductionApprovalMgr, permission: permissions.ProductionApproval},
        {label: "报价单审批", name: SystemPages.QuotationApprovalMgr, component: QuotationApprovalMgr, permission: permissions.QuotationApproval},
        {label: "大货预算审批", name: SystemPages.BudgetApprovalMgr, component: BudgetApprovalMgr, permission: permissions.BudgetApproval},
        {label: "采购收料审批", name: SystemPages.ReceiptApprovalMgr, component: ReceiptApprovalMgr, permission: permissions.ReceiptApproval},
        {label: "付款申请审批", name: SystemPages.PaymentApprovalMgr, component: PaymentApprovalMgr, permission: permissions.PaymentApproval},
        {label: "走货成本单审批", name: SystemPages.CostApprovalMgr, component: CostApprovalMgr, permission: permissions.CostApproval},
      ]
    },

  ]
})
