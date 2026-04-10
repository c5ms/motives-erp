export const SystemFormats = {
  date: 'YYYY-MM-DD',
  datetime: 'YYYY-MM-DD HH:mm:ss',
}

export const SystemCurrency = {
  USD: 'USD',
  CNY: 'CNY',
}

export const InvoiceCnyMoney = {currency: 'CNY', digits: 2}

/**
 * 两金额是否相等（按「分」取整比较，避免 0.1+0.2 类浮点误差；�?el-input-number 精度 2 一致）
 */
export function moneyAmountEquals(a: number, b: number): boolean {
  return Math.round(Number(a) * 100) === Math.round(Number(b) * 100);
}

export function roundMoneyAmount(n: number): number {
  return Math.round(Number(n) * 100) / 100;
}

/**
 * 同一合同下多笔结算单时，将「本合同抵扣合计」按各结算单金额占比分摊，得到每笔抵扣后应付（末笔吸收舍入误差）
 */
export function netPayableBySettlementIdForContract(
  settlements: ReadonlyArray<{ id?: number; totalAmount?: number }>,
  contractOffsetTotal: number
): Map<number, number> {
  const map = new Map<number, number>();
  const list = settlements
    .filter((s) => s.id != null)
    .slice()
    .sort((a, b) => (a.id ?? 0) - (b.id ?? 0));
  const gross = list.reduce((a, s) => a + roundMoneyAmount(Number(s.totalAmount ?? 0)), 0);
  if (gross <= 0 || list.length === 0) {
    for (const s of list) {
      map.set(s.id!, roundMoneyAmount(Number(s.totalAmount ?? 0)));
    }
    return map;
  }
  const pool = roundMoneyAmount(contractOffsetTotal);
  let allocated = 0;
  for (let i = 0; i < list.length; i++) {
    const s = list[i]!;
    const amt = roundMoneyAmount(Number(s.totalAmount ?? 0));
    const last = i === list.length - 1;
    let share = last ? roundMoneyAmount(pool - allocated) : roundMoneyAmount((pool * amt) / gross);
    if (!last) {
      allocated = roundMoneyAmount(allocated + share);
    }
    if (share > amt) share = amt;
    if (share < 0) share = 0;
    map.set(s.id!, roundMoneyAmount(amt - share));
  }
  return map;
}


export function expectedAdvanceOffsetTotal(need: number, prepaymentPool: number): number {
  const n = Number(need) || 0;
  const p = Number(prepaymentPool) || 0;
  if (p <= 0) return 0;
  return n > p ? p : n;
}

export const SystemDefaults={
  currency:'USD',
  BUDGET_CURRENCY:'USD',

  QUICK_ACTION_CREATE_PURCHASE_CONTRACT:'quick-action-create-purchase-contract',
  QUICK_ACTION_CREATE_PRODUCTION_CONTRACT:'quick-action-create-production-contract',
  QUICK_ACTION_CREATE_BULK_BOM:'quick-action-create-bulk-bom',
  QUICK_ACTION_CREATE_BULK_BUDGET:'quick-action-create-bulk-budget',
  QUICK_ACTION_CREATE_VAS_BOM:'quick-action-create-vas-bom'
}

export const SystemPages = {
  // 系统管理
  system_dept_mgr:             'system.dept.manager',
  system_role_mgr:             'system.role.manager',
  system_file_mgr:             'system.file.manager',

  // 审批管理
  approval_task_mgr:           'approval.task.manager',
  approval_flow_mgr:           'approval.flow.manager',

  // 基础维护
  customer_mgr:                'customer.manager',
  supplier_mgr:                'supplier.manager',
  factory_mgr:                 'factory.manager',
  forwarder_mgr:               'forwarder.manager',
  warehouse_mgr:              'warehouse.manager',
  third_party_company_mgr:     'third.party.company.manager',
  company_mgr:                 'company.manager',
  material_mgr:                'material.manager',
  material_type_mgr:           'material.type.manager',
  material_sample_order_mgr:   'material.develop.order.manager',
  material_dev_order_mgr:      'material.dev.order.manager',
  material_register_order_mgr: 'material.register.order.manager',
  clause_mgr:                  'clause.manager',
  exchange_rate_mgr:           'exchange.rate.manager',
  biz_dict_mgr:                'biz.dict.manager',
  style_mgr:                   'style.manager',

  // 订单管理
  bulk_quotation_mgr:         'bulk.bulk-quotation.manager',
  bulk_order_mgr:             'bulk.order.manager',
  bulk_plan_mgr:              'bulk.plan.manager',
  vas_bom_mgr:                'vas.bom.manager',
  bulk_budget_mgr:            'bulk.budget.mgr',
  bulk_technic_mgr:           'bulk.technic.manager',
  bulk_shipment_mgr:           'bulk.shipment.manager',
  sample_order_mgr:            'develop.order.manager',
  sample_usage_mgr:            'develop.usage.manager',
  sample_receipt_mgr:          'develop.receipt.manager',
  sample_schedule_mgr:          'develop.schedule.manager',
  sample_production_schedule_mgr: 'develop.production.schedule.manager',

  // 生产管理
  production_schedule_mgr:      'production.schedule.manager',
  production_report:            'production.report',
  production_contract_mgr:      'production.contract.manager',
  production_material_return_mgr: 'production.material.return.manager',
  production_transfer_mgr: 'production.transfer.manager',
  production_material_request_mgr: 'production.material.request.manager',

  // 采购管理
  material_purchase_order_mgr: 'material.purchase.order.manager',
  material_plan_mgr:           'material.plan.manager',
  material_purchase_mgr:        'material.purchase.manager',
  material_transfer_mgr:        'material.transfer.manager',
  purchase_contract_mgr:       'purchase.contract.manager',
  material_receipt_mgr:         'material.receipt.manager',
  material_test_request_mgr:    'material.test.request.manager',
  // 物流管理
  delivery_booking_mgr:        'delivery.booking.manager',
  delivery_request_mgr:        'delivery.request.manager',
  delivery_plan_mgr:           'delivery.plan.manager',

  // 关务
  cus_exp_request_mgr:         'cus.exp.request.manager',
  cus_exp_dec_mgr:             'cus.exp.dec.manager',
  sas_npts_eml_mgr:            'sas.npts.eml.manager',
  sas_invt_head_mgr:           'sas.invt.head.manager',
  declaration_element_template_mgr: 'declaration.element.template.manager',

  // 库存
  material_stock_mgr:           'material.stock.manager',
  garment_inventory_mgr:        'garment.inventory',
  sample_garment_inventory_mgr: 'sample.garment.inventory',
  material_inbound:             'material.inbound',
  material_outbound:            'material.outbound',
  garment_inbound:              'garment.inbound',
  garment_outbound:             'garment.outbound',
  surplus_recovery:             'surplus.recovery',
  surplus_offset:               'surplus.offset',
  stock_transfer_order_mgr:     'stock.transfer.order.manager',
  stock_collate_order_mgr:      'stock.collate.order.manager',
  warehouse_sorting:            'warehouse.sorting',

  // 财务管理
  purchase_settlement_mgr:      'purchase.settlement.manager',
  material_purchase_settlement_mgr: 'material.purchase.settlement.manager',
  material_ledger_mgr:          'material.ledger.manager',
  bulk_shipment_cost_mgr:       'bulk.shipment.cost.manager',
  production_settlement_mgr:    'production.settlement.mgr',
  delivery_booking_settlement_mgr: 'delivery.booking.settlement.manager',
  payment_production_mgr:       'payment.production.manager',
  payment_delivery_mgr:         'payment.delivery.manager',
  bill_fee_mgr:                 'bill.fee.manager',
  invoice_match_request_mgr:    'invoice.match.request.manager',
  invoice_mgr:                  'invoice.manager',
  payment_application_mgr:      'payment.application.manager',
  payment_execution_mgr:        'payment.execution.manager',
  financial_settlement_mgr:     'financial.settlement.manager',
  logistics_bill_request_mgr:    'logistics.bill.request.manager',

  // 经营分析
  shipping_insurance_mgr:       'shipping.insurance.manager',
  business_analysis:            'business.analysis.query',
  order_tracking_overview:      'order.tracking.overview',
  procurement_overview:         'procurement.overview',
  production_overview:          'production.overview',
  shipment_overview:            'shipment.overview',
  cost_overview:                'cost.overview',
  material_search_center:       'material.search.center',
  business_report:              'business.report',

  // 单据审批
  purchase_approval_mgr:        'purchase.approval.manager',
}

