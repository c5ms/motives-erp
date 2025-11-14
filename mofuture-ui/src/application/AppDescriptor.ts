import {markRaw} from "vue";
import {Audit, BankCard, ChartLine, FactoryBuilding, Home, Order, Setting, ShoppingCart, Truck, Warehousing} from "@icon-park/vue-next";
import Analysis from "@/application/view/analysis/Analysis.vue";
import Todo from "@/application/view/other/Todo.vue";
import {createApplication} from "@/framework/util/Application.ts";
import Main from "@/application/view/page/Main.vue";
import NotFound from "@/application/view/other/NotFound.vue";
import {SystemPages} from "@/application/common/const.ts";
import CompanyProfileMgr from "@/application/view/mgr/CompanyProfileMgr.vue";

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
        {label: "款式", name: SystemPages.style_mgr, path: "/StyleMgr", component: Todo, isDeveloping: true},
        {label: "客户", name: SystemPages.customer_mgr, path: "/CustomerMgr", component: Todo, isDeveloping: true},
        {label: "供应商", name: SystemPages.supplier_mgr, path: "/SupplierMgr", component: Todo, isDeveloping: true},
        {label: "加工厂", name: SystemPages.factory_mgr, path: "/FactoryMgr", component: Todo, isDeveloping: true},
        {label: "物流商", name: SystemPages.logistics_company_mgr, path: "/LogisticsCompanyMgr", component: Todo, isDeveloping: true},
        {label: "三方公司", name: SystemPages.none, path: "/None", component: Todo, isDeveloping: true},
        {label: "面料", name: SystemPages.fabric_mgr, path: "/FabricMgr", component: Todo},
        {label: "辅料", name: SystemPages.accessory_mgr, path: "/AccessoryMgr", component: Todo},
        {label: "抬头", name: SystemPages.company_profile_mgr, path: "/CompanyProfileMgr", component: CompanyProfileMgr},
        {label: "尺码", name: SystemPages.system_size_mgr, path: "/SizeMgr", component: Todo, isDeveloping: true},
        {label: "仓库", name: SystemPages.warehouse_mgr, path: "/WarehouseMgr", component: Todo, isDeveloping: true},

      ]
    },
    {
      label: "销售管理",
      icon: markRaw(Order),
      children: [
        {label: "样品单", name: SystemPages.sample_order_mgr, path: "/SampleOrderMgr", component: Todo, isDeveloping: true},
        {label: "报价单", name: SystemPages.bulk_quotation, path: "/BulkQuotation", component: Todo, isDeveloping: true},
        {label: "大货订单", name: SystemPages.bulk_order_mgr, path: "/BulkOrderMgr", component: Todo, isDeveloping: true},
        {label: "裁单", name: SystemPages.cutting_management, path: "/CuttingMgr", component: Todo, isDeveloping: true},
        {label: "大货BOM", name: SystemPages.bom_mgr, path: "/BomMgr", component: Todo, isDeveloping: true},
        {label: "预算单", name: SystemPages.budget_mgr, path: "/BudgetMgr", component: Todo, isDeveloping: true},
        {label: "销售订单", name: SystemPages.sales_order_mgr, path: "/SalesOrderMgr", component: Todo, isDeveloping: true},
        {label: "出货单", name: SystemPages.bulk_shipping, path: "/BulkShipping", component: Todo, isDeveloping: true},
        {label: "备料单", name: SystemPages.bulk_material, path: "/BulkMaterial", component: Todo, isDeveloping: true},
      ]
    },
    {
      label: "生产管理",
      icon: markRaw(FactoryBuilding),
      children: [
        {label: "大货排产", name: SystemPages.production_schedule_mgr, path: "/ProductionScheduleMgr", component: Todo},
        {label: "大货加工单", name: SystemPages.production_order_mgr, path: "/ProductionOrderMgr", component: Todo, isDeveloping: true},
        {label: "大货单耗", name: SystemPages.production_bom_mgr, path: "/ProductionBomMgr", component: Todo, isDeveloping: true},
        {label: "生产核料", name: SystemPages.production_material_check, path: "/ProductionMaterialCheck", component: Todo, isDeveloping: true},

      ]
    },
    {
      label: "采购管理",
      icon: markRaw(ShoppingCart),
      children: [
        {label: "物料采购需求", name: SystemPages.material_requirement_mgr, path: "/MaterialRequirementMgr", component: Todo, isDeveloping: true},
        {label: "物料采购单", name: SystemPages.purchase_order_mgr, path: "/PurchaseOrderMgr", component: Todo, isDeveloping: true},
        {label: "成衣采购单", name: SystemPages.garment_purchase, path: "/GarmentPurchase", component: Todo, isDeveloping: true},
        {label: "工厂收料单", name: SystemPages.factory_receipt, path: "/FactoryReceipt", component: Todo, isDeveloping: true},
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
      label: "物流管理",
      icon: markRaw(Truck),
      children: [
        {label: "订舱委托", name: SystemPages.booking_commission, path: "/BookingCommission", component: Todo, isDeveloping: true},
        {label: "物料出口", name: SystemPages.material_export, path: "/MaterialExport", component: Todo, isDeveloping: true},
      ]
    },

    {
      label: "财务管理",
      icon: markRaw(BankCard),
      children: [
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


