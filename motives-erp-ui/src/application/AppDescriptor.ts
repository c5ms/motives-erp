import {markRaw} from "vue";
import {Audit, BankCard, ChartLine, FactoryBuilding, Home, Label, Order, Setting, ShoppingCart, Truck, Warehousing} from "@icon-park/vue-next";
import Analysis from "@/application/view/analysis/Analysis.vue";
import Todo from "@/application/page/Todo.vue";
import {createApplication} from "@/framework/util/Application.ts";
import Main from "@/application/page/Main.vue";
import {SystemPages} from "@/application/common/const.ts";
import CompanyProfileMgr from "@/application/view/manager/CompanyProfileMgr.vue";
import SupplierMgr from "@/application/view/manager/SupplierMgr.vue";
import SupplierV2Mgr from "@/application/view/manager/SupplierV2Mgr.vue";
import CustomerMgr from "@/application/view/manager/CustomerMgr.vue";
import CustomerV2Mgr from "@/application/view/manager/CustomerV2Mgr.vue";
import MaterialMgr from "@/application/view/manager/MaterialMgr.vue";
import ClauseMgr from "@/application/view/manager/ClauseMgr.vue";
import BizDictMgr from "@/application/view/manager/BizDictMgr.vue";
import FactoryMgr from "@/application/view/manager/FactoryMgr.vue";
import FactoryV2Mgr from "@/application/view/manager/FactoryV2Mgr.vue";
import ThirdCompanyMgr from "@/application/view/manager/ThirdCompanyMgr.vue";
import LogisticsCompanyMgr from "@/application/view/manager/LogisticsCompanyMgr.vue";
import BulkOrderMgr from "@/application/view/manager/BulkOrderMgr.vue";
import BulkQuotationMgr from "@/application/view/manager/BulkQuotationMgr.vue";
import BulkPlanMgr from "@/application/view/manager/BulkPlanMgr.vue";
import BulkBudgetMgr from "@/application/view/manager/BulkBudgetMgr.vue";
import ProductionPlanMgr from "@/application/view/manager/ProductionPlanMgr.vue";
import StyleMgr from "@/application/view/manager/StyleMgr.vue";
import SysFileMgr from "@/application/view/manager/SysFileMgr.vue";
import PurchaseSettlementMgr from "@/application/view/manager/PurchaseSettlementMgr.vue";
import NotFound from "@/application/page/NotFound.vue";
import ProductionContractMgr from "@/application/view/manager/ProductionContractMgr.vue";
import ProductionScheduleMgr from "@/application/view/manager/ProductionScheduleMgr.vue";
import ProductionReportMgr from "@/application/view/manager/ProductionReportMgr.vue";
import MaterialScheduleMgr from "@/application/view/manager/MaterialScheduleMgr.vue";
import MaterialPlanMgr from "@/application/view/manager/MaterialPlanMgr.vue";
import PurchaseContractMgr from "@/application/view/manager/PurchaseContractMgr.vue";
import UserMgr from "@/application/view/manager/UserMgr.vue";
import DeptMgr from "@/application/view/manager/DeptMgr.vue";
import MaterialInventory from "@/application/view/manager/MaterialInventory.vue";
import GarmentInventory from "@/application/view/manager/GarmentInventory.vue";
import MaterialPreparationMgr from "@/application/view/manager/MaterialPreparationMgr.vue";
import ProductionSettlementMgr from "@/application/view/manager/ProductionSettlementMgr.vue";
import PurchaseApprovalMgr from "@/application/view/manager/PurchaseApprovalMgr.vue";
import FactoryMaterialRemainderMgr from "@/application/view/manager/FactoryMaterialRemainderMgr.vue";
import MaterialReceiptMgr from "@/application/view/manager/MaterialReceiptMgr.vue";
import MaterialSearch from "@/application/view/manager/MaterialSearch.vue";
import MaterialTypeMgr from "@/application/view/manager/MaterialTypeMgr.vue";
import MaterialPriceMgr from "@/application/view/manager/MaterialPriceMgr.vue";


export default createApplication({
  useAuth: import.meta.env.PROD,
  noDevMenu: import.meta.env.PROD || false,
  home: Analysis,
  main: Main,
  notFound: NotFound,
  menus: [
    {
      label: "基础管理",
      icon: markRaw(Setting),
      children: [
        {label: "用户管理", name: "user_mgr", path: "/UserMgr", component: UserMgr},
        {label: "组织架构", name: SystemPages.system_dept_mgr, path: "/DeptMgr", component: DeptMgr},
        {label: "客户", name: SystemPages.customer_mgr, path: "/CustomerMgr", component: CustomerMgr},
        {label: "客户管理 v2", name: "customer_v2_mgr", path: "/CustomerV2Mgr", component: CustomerV2Mgr},
        {label: "供应商", name: SystemPages.supplier_mgr, path: "/SupplierMgr", component: SupplierMgr},
        {label: "供应商管理 v2", name: "supplier_v2_mgr", path: "/SupplierV2Mgr", component: SupplierV2Mgr},
        {label: "加工厂", name: SystemPages.factory_mgr, path: "/FactoryMgr", component: FactoryMgr},
        {label: "加工厂管理 v2", name: "factory_v2_mgr", path: "/FactoryV2Mgr", component: FactoryV2Mgr},
        {label: "物流公司", name: SystemPages.logistics_company_mgr, path: "/LogisticsCompanyMgr", component: LogisticsCompanyMgr},
        {label: "三方公司", name: SystemPages.third_party_company_mgr, path: "/ThirdCompanyMgr", component: ThirdCompanyMgr},
        {label: "公司抬头", name: SystemPages.company_profile_mgr, path: "/CompanyProfileMgr", component: CompanyProfileMgr},
        {label: "条款", name: SystemPages.clause_mgr, path: "/ClauseMgr", component: ClauseMgr},
        {label: "款式", name: SystemPages.style_mgr, path: "/StyleMgr", component: StyleMgr},
        {label: "业务字典", name: SystemPages.biz_dict_mgr, path: "/BizDictMgr", component: BizDictMgr},
        {label: "系统文件", name: SystemPages.system_file_mgr, path: "/SysFileMgr", component: SysFileMgr},
      ]
    },
    {
      label: "物料管理",
      icon: markRaw(Home),
      children: [
        {label: "物料分类", name: SystemPages.material_type_mgr, path: "/MaterialTypeMgr", component: MaterialTypeMgr},
        {label: "物料档案", name: SystemPages.material_mgr, path: "/MaterialMgr", component: MaterialMgr},
        {label: "物料价格", name: SystemPages.material_price_mgr, path: "/MaterialPriceMgr", component: MaterialPriceMgr},
      ]
    },
    {
      label: "订单管理",
      icon: markRaw(Order),
      children: [
        {label: "大货报价", name: SystemPages.bulk_quotation_mgr, path: "/BulkQuotationMgr", component: BulkQuotationMgr},
        {label: "大货订单", name: SystemPages.bulk_order_mgr, path: "/BulkOrderMgr", component: BulkOrderMgr},
        {label: "大货预算", name: SystemPages.bulk_budget_mgr, path: "/BulkBudgetMgr", component: BulkBudgetMgr},
        {label: "大货计划", name: SystemPages.bulk_plan_mgr, path: "/BulkPlanMgr", component: BulkPlanMgr},
        {label: "备料单", name: SystemPages.material_preparation_mgr, path: "/MaterialPreparationMgr", component: MaterialPreparationMgr},
      ]
    },
    {
      label: "生产管理",
      icon: markRaw(FactoryBuilding),
      children: [
        {label: "生产计划", name: SystemPages.production_plan_mgr, path: "/ProductionPlanMgr", component: ProductionPlanMgr},
        {label: "排产跟踪", name: SystemPages.production_schedule_mgr, path: "/ProductionScheduleMgr", component: ProductionScheduleMgr},
        {label: "生产日报", name: SystemPages.production_report, path: "/ProductionReportMgr", component: ProductionReportMgr},
        {label: "加工合同", name: SystemPages.production_contract_mgr, path: "/ProductionContractMgr", component: ProductionContractMgr},
        {label: "生产核料", name: SystemPages.factory_material_remainder_mgr, path: "/FactoryMaterialRemainderMgr", component: FactoryMaterialRemainderMgr},
      ]
    },
    {
      label: "采购管理",
      icon: markRaw(ShoppingCart),
      children: [
        {label: "物料计划", name: SystemPages.material_plan_mgr, path: "/MaterialPlanMgr", component: MaterialPlanMgr},
        {label: "采购跟踪", name: SystemPages.material_schedule_mgr, path: "/MaterialScheduleMgr", component: MaterialScheduleMgr},
        {label: "采购合同", name: SystemPages.purchase_contract_mgr, path: "/PurchaseContractMgr", component: PurchaseContractMgr},
        {label: "采购入库", name: SystemPages.material_receipt_mgr, path: "/MaterialReceiptMgr", component: MaterialReceiptMgr},
      ]
    },
    {
      label: "物流管理",
      icon: markRaw(Truck),
      children: [
        {label: "出运计划", name: SystemPages.delivery_plan_mgr, path: "/DeliveryPlanMgr", component: Todo},
      ]
    },

    {
      label: "库存",
      icon: markRaw(Warehousing),
      children: [
        {label: "物料库存", name: SystemPages.material_inventory_mgr, path: "/MaterialInventory", component: MaterialInventory},
        {label: "成衣库存", name: SystemPages.garment_inventory_mgr, path: "/GarmentInventory", component: GarmentInventory},
        {label: "物料入库", name: SystemPages.material_inbound, path: "/MaterialInbound", component: Todo, isDeveloping: true},
        {label: "物料出库", name: SystemPages.material_outbound, path: "/MaterialOutbound", component: Todo, isDeveloping: true},
        {label: "成衣入库", name: SystemPages.garment_inbound, path: "/GarmentInbound", component: Todo, isDeveloping: true},
        {label: "成衣出库", name: SystemPages.garment_outbound, path: "/GarmentOutbound", component: Todo, isDeveloping: true},
        {label: "余料回收", name: SystemPages.surplus_recovery, path: "/SurplusRecovery", component: Todo, isDeveloping: true},
        {label: "余料抵消", name: SystemPages.surplus_offset, path: "/SurplusOffset", component: Todo, isDeveloping: true},
        {label: "库存调拨", name: SystemPages.inventory_transfer, path: "/InventoryTransfer", component: Todo, isDeveloping: true},
        {label: "库存盘点", name: SystemPages.inventory_check, path: "/InventoryCheck", component: Todo, isDeveloping: true},
        {label: "仓库理货", name: SystemPages.warehouse_sorting, path: "/WarehouseSorting", component: Todo, isDeveloping: true},
      ]
    },


    {
      label: "财务管理",
      icon: markRaw(BankCard),
      children: [
        {label: "采购结算", name: SystemPages.purchase_settlement_mgr, path: "/PurchaseSettlementMgr", component: PurchaseSettlementMgr},
        {label: "生产结算", name: SystemPages.production_settlement_mgr, path: "/ProductionSettlementMgr", component: ProductionSettlementMgr},
        {label: "出运结算", name: SystemPages.payment_delivery_mgr, path: "/paymentDelivery", component: Todo, isDeveloping: true},
        {label: "费用登记", name: SystemPages.payment_register_mgr, path: "/PaymentRegister", component: Todo, isDeveloping: true},
        {label: "付款申请", name: SystemPages.payment_application_mgr, path: "/PaymentApplication", component: Todo, isDeveloping: true},
        {label: "付款执行", name: SystemPages.payment_execution_mgr, path: "/PaymentExecution", component: Todo, isDeveloping: true},
        {label: "财务决算", name: SystemPages.financial_settlement_mgr, path: "/FinancialSettlement", component: Todo, isDeveloping: true},
      ]
    },

    {
      label: "经营分析",
      icon: markRaw(ChartLine),
      children: [
        {label: "出运险管理", name: SystemPages.shipping_insurance_mgr, path: "/ShippingInsurance", component: Todo, isDeveloping: true},
        {label: "经营分析", name: SystemPages.business_analysis, path: "/BusinessAnalysis", component: Analysis},
        {label: "经营报表", name: SystemPages.business_report, path: "/BusinessReport", component: Todo, isDeveloping: true},
      ]
    },

    {
      label: "单据审批",
      icon: markRaw(Audit),
      children: [
        {label: "采购审批", name: SystemPages.purchase_approval_mgr, path: "/PurchaseApprovalMgr", component: PurchaseApprovalMgr},
      ]
    },

    {
      label: "实验功能",
      icon: markRaw(Label),
      children: [
        {label: "物料查询", name: "MaterialSearch", path: "/materialSearch", component: MaterialSearch},
      ]
    },


  ]
})


