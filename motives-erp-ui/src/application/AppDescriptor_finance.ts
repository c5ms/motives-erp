{
      label: "财务",
      icon: markRaw(CreditCard),
      children: [
        {label: "采购费结算", name: SystemPages.material_purchase_settlement_mgr, path: "/MaterialPurchaseSettlementMgr", component: MaterialPurchaseSettlementMgr},
        {label: "加工费结算", name: SystemPages.production_settlement_mgr, path: "/ProductionSettlementMgr", component: ProductionSettlementMgr},
        {label: "船务费结算", name: SystemPages.delivery_booking_settlement_mgr, path: "/DeliveryBookingSettlementMgr", component: DeliveryBookingSettlementMgr},
        {label: "物料台账", name: SystemPages.material_ledger_mgr, path: "/MaterialLedgerMgr", component: MaterialLedgerMgr},
        {label: "走货成本单", name: SystemPages.bulk_shipment_cost_mgr, path: "/BulkShipmentCostMgr", component: BulkShipmentCostMgr},
        {label: "物流账单", name: SystemPages.logistics_bill_request_mgr, path: "/LogisticsBillRequestMgr", component: LogisticsBillRequestMgr},
        {label: "费用登记", name: SystemPages.bill_fee_mgr, path: "/BillFeeMgr", component: BillFeeMgr},
        {label: "发票单据", name: SystemPages.invoice_mgr, path: "/InvoiceMgr", component: InvoiceMgr},
        {label: "发票登记", name: SystemPages.invoice_match_request_mgr, path: "/InvoiceMatchRequestMgr", component: InvoiceMatchRequestMgr},
        {label: "付款申请", name: SystemPages.payment_application_mgr, path: "/PaymentRequestMgr", component: PaymentRequestMgr},
        {label: "付款执行", name: SystemPages.payment_execution_mgr, path: "/PaymentExecution", isDeveloping: true},
        {label: "财务决算", name: SystemPages.financial_settlement_mgr, path: "/FinancialSettlement", isDeveloping: true},
      ]
    },