import os
import re
from pathlib import Path

UI_ROOT = Path('D:/codes/motives-erp/motives-erp-ui/src')
SYSTEM_PAGES_FILE = UI_ROOT / 'application/common/SystemPages.ts'

MAPPING = {
    'dept_mgr': 'DeptMgr',
    'role_mgr': 'RoleMgr',
    'purchase_position_mgr': 'PurchasePositionMgr',
    'purchase_position_auth_mgr': 'PurchaseRoleAuthMgr',
    'file_mgr': 'SysFileMgr',
    'customer_mgr': 'CustomerMgr',
    'supplier_mgr': 'SupplierMgr',
    'factory_mgr': 'FactoryMgr',
    'forwarder_mgr': 'ForwarderMgr',
    'warehouse_mgr': 'WarehouseMgr',
    'third_company_mgr': 'ThirdCompanyMgr',
    'company_mgr': 'CompanyMgr',
    'clause_mgr': 'ClauseMgr',
    'tariff_rate_mgr': 'TariffRateMgr',
    'exchange_rate_mgr': 'ExchangeRateMgr',
    'profit_rate_mgr': 'ProfitRateMgr',
    'biz_dict_mgr': 'BizDictMgr',
    'style_mgr': 'StyleMgr',
    'material_type_mgr': 'MaterialTypeMgr',
    'material_mgr': 'MaterialMgr',
    'material_register_order_mgr': 'MaterialRegisterOrderMgr',
    'material_dev_order_mgr': 'MaterialDevOrderMgr',
    'sample_order_mgr': 'SampleOrderMgr',
    'sample_material_request_mgr': 'SampleMaterialRequestMgr',
    'sample_schedule_mgr': 'SampleProductionScheduleMgr',
    'sample_usage_mgr': 'SampleUsageMgr',
    'bulk_quotation_mgr': 'BulkQuotationMgr',
    'bulk_order_mgr': 'BulkOrderMgr',
    'bulk_budget_mgr': 'BulkBudgetMgr',
    'bulk_bom_mgr': 'BulkBomMgr',
    'bulk_plan_mgr': 'BulkBomMgr',
    'bulk_technic_mgr': 'BulkTechnicMgr',
    'vas_bom_mgr': 'VasBomMgr',
    'bulk_shipment_mgr': 'BulkShipmentMgr',
    'production_schedule_mgr': 'ProductionScheduleMgr',
    'production_material_request_mgr': 'ProductionMaterialRequestMgr',
    'production_report': 'ProductionReportMgr',
    'production_contract_mgr': 'ProductionContractMgr',
    'production_material_return_mgr': 'ProductionMaterialReturnMgr',
    'production_transfer_mgr': 'ProductionTransferMgr',
    'purchase_request_mgr': 'PurchaseRequestMgr',
    'purchase_sample_application_mgr': 'PurchaseSampleApplicationMgr',
    'material_request_mgr': 'MaterialRequestMgr',
    'material_purchase_schedule_mgr': 'PurchaseScheduleMgr',
    'purchase_contract_mgr': 'PurchaseOrderMgr',
    'material_receipt_mgr': 'MaterialReceiptMgr',
    'material_batch_query_mgr': 'MaterialBatchMgr',
    'export_order_mgr': 'ExportOrderMgr',
    'shipment_booking_mgr': 'ShipmentBookingMgr',
    'shipment_order_mgr': 'ShipmentOrderMgr',
    'logistics_acceptance_mgr': 'LogisticsAcceptanceMgr',
    'customs_request_mgr': 'CustomsRequestMgr',
    'declaration_element_mgr': 'DeclarationElementMgr',
    'sas_npts_eml_mgr': 'SasNptsEmlMgr',
    'sas_invt_head_mgr': 'SasInvtHeadMgr',
    'material_stock_mgr': 'MaterialStockMgr',
    'garment_stock_mgr': 'GarmentStockMgr',
    'sample_garment_stock_mgr': 'SampleGarmentStockMgr',
    'sample_garment_inbound_mgr': 'SampleGarmentInboundMgr',
    'sample_garment_outbound_mgr': 'SampleGarmentOutboundMgr',
    'sample_garment_borrow_mgr': 'SampleGarmentBorrowMgr',
    'material_transfer_schedule_mgr': 'MaterialTransferScheduleMgr',
    'stock_transfer_order_mgr': 'StockTransferOrderMgr',
    'stock_collate_order_mgr': 'StockCollateOrderMgr',
    'purchase_settlement_mgr': 'PurchaseSettlementMgr',
    'production_settlement_mgr': 'ProductionSettlementMgr',
    'logistics_settlement_mgr': 'LogisticsSettlementMgr',
    'material_inbound_ledger_mgr': 'MaterialInboundLedgerMgr',
    'material_intercompany_ledger_mgr': 'MaterialIntercompanyLedgerMgr',
    'bulk_shipment_cost_mgr': 'BulkCostMgr',
    'financial_cost_report': 'FinancialCostReport',
    'domestic_shipment_cost_report': 'DomesticShipmentCostReport',
    'overseas_shipment_cost_report': 'OverseasShipmentCostReport',
    'amoeba_consolidated_cost_report': 'AmoebaConsolidatedCostReport',
    'logistics_bill_request_mgr': 'LogisticsBillRequestMgr',
    'other_fee_mgr': 'OtherFeeMgr',
    'other_fee_bill_mgr': 'OtherFeeMgr',
    'invoice_mgr': 'InvoiceMgr',
    'invoice_match_request_mgr': 'InvoiceMatchRequestMgr',
    'payment_request_mgr': 'PaymentRequestMgr',
    'counterpart_report': 'CounterpartReport',
    'garment_invoice_counterpart_mgr': 'GarmentInvoiceCounterpartMgr',
    'purchase_testing_fee_report': 'PurchaseTestingFeeReport',
    'purchase_approval_mgr': 'PurchaseApprovalMgr',
    'production_approval_mgr': 'ProductionApprovalMgr',
    'quotation_approval_mgr': 'QuotationApprovalMgr',
    'budget_approval_mgr': 'BudgetApprovalMgr',
    'receipt_approval_mgr': 'ReceiptApprovalMgr',
    'payment_approval_mgr': 'PaymentApprovalMgr',
    'cost_approval_mgr': 'CostApprovalMgr'
}

def rewrite_system_pages():
    unique_keys = set(MAPPING.values())
    lines = [f"  {key}: '{key}'," for key in sorted(unique_keys)]
    with open(SYSTEM_PAGES_FILE, 'w', encoding='utf-8') as f:
        f.write("export const SystemPages = {\n")
        f.write("\n".join(lines))
        f.write("\n};\n")

def replace_references():
    count = 0
    for pattern in ['**/*.ts', '**/*.vue']:
        for file_path in UI_ROOT.glob(pattern):
            if file_path == SYSTEM_PAGES_FILE:
                continue
            try:
                content = file_path.read_text(encoding='utf-8')
                original = content
                for old_key, new_key in MAPPING.items():
                    content = re.sub(
                        rf"SystemPages\.{old_key}",
                        f"SystemPages.{new_key}",
                        content
                    )
                if content != original:
                    file_path.write_text(content, encoding='utf-8')
                    count += 1
                    print(f"Updated: {file_path.relative_to(UI_ROOT)}")
            except Exception as e:
                print(f"Error: {file_path}: {e}")
    return count

if __name__ == '__main__':
    print("Step 1: Rewrite SystemPages.ts...")
    rewrite_system_pages()
    print("Done")
    
    print("\nStep 2: Replace references...")
    count = replace_references()
    print(f"Updated {count} files")
    
    print(f"\nCompleted! Processed {len(MAPPING)} mappings.")