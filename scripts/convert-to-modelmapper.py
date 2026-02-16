#!/usr/bin/env python3
"""
Batch convert converter files from new+set to modelMapper pattern.
Only handles simple cases - adds ModelMapper and replaces return new XxxDto()... with modelMapper.map().
Complex converters with associations need manual handling.
"""
import os
import re

CONVERTER_DIR = "motives-erp-service/src/main/java/com/motiveschina/erp/application/converter"

# Files that need ModelMapper - simple 1:1 mapping, no associations
SIMPLE_CONVERTERS = [
    "MaterialTransferConverter",
    "MaterialPurchaseConverter",
    "MaterialPurchaseContractEntryConverter",
    "MaterialRegisterOrderConverter",
    "InventoryTransferOrderConverter",
    "BulkMaterialConverter",
    "BulkQuotationConverter",
    "BulkBomConverter",
    "BulkBudgetConverter",
    "ProductionReportConverter",
    "ProductionScheduleConverter",
    "BulkShipmentConverter",
    "DeliveryRequestConverter",
    "CusExpRequestConverter",
    "DeliveryBookingConverter",
    "MaterialPurchaseReceiptConverter",
    "MaterialPurchaseReturnConverter",
    "ProductionMaterialReturnConverter",
    "MaterialPurchaseContractConverter",
    "MaterialRequestConverter",
    "MaterialPurchaseOrderConverter",
    "MaterialDevOrderConverter",
    "MaterialSampleOrderConverter",
    "MaterialPurchaseContractItemConverter",
    "PurchaseApprovalConverter",
    "ProductionSettlementRequestConverter",
    "ProductionContractItemConverter",
    "ProductionContractConverter",
    "DingUserConvertor",
    "ProductionRequestConverter",
    "BulkTechnicConverter",
    "DeliverySettlementRequestConverter",
    "PurchaseSettlementRequestConverter",
]

# This script is for reference - actual conversion done via search_replace
print("Use search_replace for each converter")
