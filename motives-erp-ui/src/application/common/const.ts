export const SystemFormats = {
  date: 'YYYY-MM-DD',
  datetime: 'YYYY-MM-DD HH:mm:ss',
}

export const SystemDefaults={
  currency:'USD'
}

export const SystemPages = {
  // 系统管理
  system_dept_mgr:             'system.dept.mgr',
  system_file_mgr:             'system.file.mgr',

  // 审批管理
  approval_task_mgr:           'approval.task.mgr',
  approval_flow_mgr:           'approval.flow.mgr',

  // 基础维护
  customer_mgr:                'customer.mgr',
  supplier_mgr:                'supplier.mgr',
  factory_mgr:                 'factory.mgr',
  logistics_company_mgr:       'logistics.company.mgr',
  third_party_company_mgr:     'third.party.company.mgr',
  company_profile_mgr:         'company.profile.mgr',
  material_mgr:                'material.mgr',
  supplier_material_mgr:       'supplier.material.mgr',
  clause_mgr:                  'clause.mgr',
  biz_dict_mgr:                'biz.dict.mgr',
  style_mgr:                   'style.mgr',

  // 订单管理
  bulk_quotation_mgr:         'bulk.bulk-quotation.mgr',
  bulk_order_mgr:             'bulk.order.mgr',
  bulk_plan_mgr:              'bulk.plan.mgr',

  // 生产管理
  production_plan_mgr:         'production.plan.mgr',
  production_schedule_mgr:      'production.schedule.mgr',
  production_report:            'production.report',
  production_contract_mgr:      'production.contract.mgr',

  // 采购管理
  material_plan_mgr:           'material.plan.mgr',
  material_schedule_mgr:        'material.schedule.mgr',
  purchase_contract_mgr:       'purchase.contract.mgr',

  // 物流管理
  delivery_plan_mgr:           'delivery.plan.mgr',

  // 库存管理
  inventory_mgr:               'inventory.mgr',
  material_inbound:             'material.inbound',
  material_outbound:            'material.outbound',
  garment_inbound:              'garment.inbound',
  garment_outbound:             'garment.outbound',
  surplus_recovery:             'surplus.recovery',
  surplus_offset:               'surplus.offset',
  inventory_transfer:           'inventory.transfer',
  inventory_check:              'inventory.check',
  warehouse_sorting:            'warehouse.sorting',

  // 财务管理
  purchase_settlement_mgr:      'purchase.settlement.mgr',
  payment_production_mgr:       'payment.production.mgr',
  payment_delivery_mgr:         'payment.delivery.mgr',
  payment_register_mgr:         'payment.register.mgr',
  payment_application_mgr:      'payment.application.mgr',
  payment_execution_mgr:        'payment.execution.mgr',
  financial_settlement_mgr:     'financial.settlement.mgr',

  // 经营分析
  shipping_insurance_mgr:       'shipping.insurance.mgr',
  business_analysis:            'business.analysis.query',
  business_report:              'business.report',
}
