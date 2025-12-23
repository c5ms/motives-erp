import {markRaw} from "vue";
import {Audit, BankCard, ChartLine, FactoryBuilding, Home, Order, Setting, ShoppingCart, Truck, Warehousing} from "@icon-park/vue-next";
import Analysis from "@/application/view/analysis/Analysis.vue";
import Todo from "@/application/page/Todo.vue";
import {createApplication} from "@/framework/util/Application.ts";
import Main from "@/application/page/Main.vue";
import {SystemPages} from "@/application/common/const.ts";
import CompanyProfileMgr from "@/application/view/mgr/CompanyProfileMgr.vue";
import SupplierMgr from "@/application/view/mgr/SupplierMgr.vue";
import CustomerMgr from "@/application/view/mgr/CustomerMgr.vue";
import MaterialMgr from "@/application/view/mgr/MaterialMgr.vue";
import ClauseMgr from "@/application/view/mgr/ClauseMgr.vue";
import BizDictMgr from "@/application/view/mgr/BizDictMgr.vue";
import FactoryMgr from "@/application/view/mgr/FactoryMgr.vue";
import ThirdCompanyMgr from "./view/mgr/ThirdCompanyMgr.vue";
import LogisticsCompanyMgr from "@/application/view/mgr/LogisticsCompanyMgr.vue";
import SalesOrderMgr from "@/application/view/mgr/SalesOrderMgr.vue";
import QuotationMgr from "@/application/view/mgr/QuotationMgr.vue";
import SalesOrderPlanMgr from "@/application/view/mgr/SalesOrderPlanMgr.vue";
import SupplierMaterialMgr from "@/application/view/mgr/SupplierMaterialMgr.vue";
import ProductionPlanMgr from "@/application/view/mgr/ProductionPlanMgr.vue";
import DeliveryPlanMgr from "@/application/view/mgr/DeliveryPlanMgr.vue";
import MaterialPlanMgr from "@/application/view/mgr/MaterialPlanMgr.vue";
import StyleMgr from "@/application/view/mgr/StyleMgr.vue";
import SysFileMgr from "@/application/view/mgr/SysFileMgr.vue";
import PurchaseSettlement from "@/application/view/mgr/PurchaseSettlement.vue";
import NotFound from "@/application/page/NotFound.vue";
import MaterialPurchaseOrderMgr from "@/application/view/mgr/MaterialPurchaseOrderMgr.vue";
import ProductionContractMgr from "@/application/view/mgr/ProductionContractMgr.vue";
import ProductionScheduleMgr from "@/application/view/mgr/ProductionScheduleMgr.vue";
import ProductionReportMgr from "@/application/view/mgr/ProductionReportMgr.vue";
import MaterialPurchaseHistoryMgr from "@/application/view/mgr/MaterialPurchaseHistoryMgr.vue";
import MaterialScheduleMgr from "@/application/view/mgr/MaterialScheduleMgr.vue";
import MaterialPlanMgrV2 from "@/application/view/mgr/MaterialPlanMgrV2.vue";
import PurchaseContractMgr from "@/application/view/mgr/PurchaseContractMgr.vue";

export default createApplication({
  useAuth: false,
  noDevMenu: import.meta.env.PROD || false,
  home: Analysis,
  main: Main,
  notFound: NotFound,
  menus: [
    {
      label: "系统管理",
      icon: markRaw(Setting),
      children: [
        {label: "审批任务", name: SystemPages.approval_task_mgr, path: "/ReviewTaskMgr", component: Todo, isDeveloping: true},
        {label: "审批办理", name: SystemPages.approval_flow_mgr, path: "/ReviewFlowMgr", component: Todo, isDeveloping: true},
        {label: "部门管理", name: SystemPages.system_dept_mgr, path: "/DepartmentMgr", component: Todo, isDeveloping: true},
      ]
    },
    {
      label: "基础维护",
      icon: markRaw(Home),
      children: [
        {label: "客户", name: SystemPages.customer_mgr, path: "/CustomerMgr", component: CustomerMgr},
        {label: "供应商", name: SystemPages.supplier_mgr, path: "/SupplierMgr", component: SupplierMgr},
        {label: "加工厂", name: SystemPages.factory_mgr, path: "/FactoryMgr", component: FactoryMgr},
        {label: "物流公司", name: SystemPages.logistics_company_mgr, path: "/LogisticsCompanyMgr", component: LogisticsCompanyMgr},
        {label: "三方公司", name: SystemPages.third_party_company_mgr, path: "/ThirdCompanyMgr", component: ThirdCompanyMgr},
        {label: "公司抬头", name: SystemPages.company_profile_mgr, path: "/CompanyProfileMgr", component: CompanyProfileMgr},
        {label: "物料字典", name: SystemPages.material_mgr, path: "/MaterialMgr", component: MaterialMgr},
        {label: "供应商物料", name: SystemPages.supplier_material_mgr, path: "/SupplierMaterialMgr", component: SupplierMaterialMgr},
        {label: "条款", name: SystemPages.clause_mgr, path: "/ClauseMgr", component: ClauseMgr},
        {label: "业务字典", name: SystemPages.biz_dict_mgr, path: "/BizDictMgr", component: BizDictMgr},
        {label: "款式", name: SystemPages.style_mgr, path: "/StyleMgr", component: StyleMgr},
        {label: "系统文件", name: SystemPages.system_file_mgr, path: "/SysFileMgr", component: SysFileMgr},
      ]
    },
    {
      label: "订单管理",
      icon: markRaw(Order),
      children: [
        {label: "报价单", name: SystemPages.bulk_quotation, path: "/QuotationMgr", component: QuotationMgr},
        {label: "大货订单", name: SystemPages.sales_order_mgr, path: "/SalesOrderMgr", component: SalesOrderMgr},
        {label: "大货计划", name: SystemPages.sales_order_plan_mgr, path: "/SalesOrderPlanMgr", component: SalesOrderPlanMgr},
        {label: "出运计划", name: SystemPages.delivery_plan_mgr, path: "/DeliveryPlanMgr", component: DeliveryPlanMgr},
      ]
    },
    {
      label: "生产管理",
      icon: markRaw(FactoryBuilding),
      children: [
        {label: "生产计划", name: SystemPages.production_plan_mgr, path: "/ProductionPlanMgr", component: ProductionPlanMgr},
        {label: "排产跟踪", name: SystemPages.production_schedule_mgr, path: "/ProductionScheduleMgr", component: ProductionScheduleMgr},
        {label: "生产日报", name: SystemPages.production_report_mgr, path: "/ProductionReportMgr", component: ProductionReportMgr},
        {label: "加工合同", name: SystemPages.production_contract_mgr, path: "/ProductionContractMgr", component: ProductionContractMgr},
      ]
    },
    {
      label: "采购管理",
      icon: markRaw(ShoppingCart),
      children: [
        {label: "物料计划", name: SystemPages.material_plan_mgr, path: "/MaterialPlanMgr", component: MaterialPlanMgrV2},
        {label: "物料跟踪", name: SystemPages.material_schedule_mgr, path: "/MaterialScheduleMgr", component: MaterialScheduleMgr},
        {label: "物料采购单", name: SystemPages.purchase_order_mgr, path: "/PurchaseOrderMgr", component: MaterialPurchaseOrderMgr},
        {label: "物料采购历史", name: SystemPages.material_purchase_history_mgr, path: "/MaterialPurchaseHistoryMgr", component: MaterialPurchaseHistoryMgr},
        {label: "成衣采购单", name: SystemPages.garment_purchase, path: "/GarmentPurchase", component: Todo, isDeveloping: true},
        {label: "采购合同", name: SystemPages.purchase_contract_mgr, path: "/PurchaseContractMgr", component: PurchaseContractMgr},
        {label: "工厂收料单", name: SystemPages.factory_receipt, path: "/FactoryReceipt", component: Todo, isDeveloping: true},
      ]
    },


    {
      label: "物流管理",
      icon: markRaw(Truck),
      children: [
        {label: "订舱委托", name: SystemPages.booking_commission, path: "/BookingCommission", component: Todo, isDeveloping: true},
        {label: "物料出口", name: SystemPages.material_export, path: "/MaterialExport", component: Todo, isDeveloping: true},
      ]
    },

    {
      label: "库存管理",
      icon: markRaw(Warehousing),
      children: [
        {label: "库存管理", name: SystemPages.inventory_mgr, path: "/InventoryMgr", component: Todo, isDeveloping: true},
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
        {label: "采购结算", name: SystemPages.purchase_settlement, path: "/PurchaseSettlement", component: PurchaseSettlement},
        {label: "生产结算", name: SystemPages.payment_production, path: "/paymentProduction", component: Todo, isDeveloping: true},
        {label: "出运结算", name: SystemPages.payment_delivery, path: "/paymentDelivery", component: Todo, isDeveloping: true},
        {label: "费用登记", name: SystemPages.payment_register, path: "/PaymentRegister", component: Todo, isDeveloping: true},
        {label: "付款申请", name: SystemPages.payment_application, path: "/PaymentApplication", component: Todo, isDeveloping: true},
        {label: "付款执行", name: SystemPages.payment_execution, path: "/PaymentExecution", component: Todo, isDeveloping: true},
        {label: "财务决算", name: SystemPages.financial_settlement, path: "/FinancialSettlement", component: Todo, isDeveloping: true},
      ]
    },

    {
      label: "经营分析",
      icon: markRaw(ChartLine),
      children: [
        {label: "出运险管理", name: SystemPages.shipping_insurance, path: "/ShippingInsurance", component: Todo, isDeveloping: true},
        {label: "经营分析", name: SystemPages.business_analysis, path: "/BusinessAnalysis", component: Analysis},
        {label: "经营报表", name: SystemPages.business_report, path: "/BusinessReport", component: Todo, isDeveloping: true},
      ]
    },

    {
      label: "单据审批",
      icon: markRaw(Audit),
      children: []
    },


  ]
})


