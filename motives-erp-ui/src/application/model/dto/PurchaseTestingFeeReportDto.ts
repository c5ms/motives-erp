import type { PurchaseTestingFeeReportItemDto } from '@/application/model/dto/PurchaseTestingFeeReportItemDto.ts';

export interface PurchaseTestingFeeReportDto {
  items?: Array<PurchaseTestingFeeReportItemDto>;
  summaryByCurrency?: Record<string, number>;
  supplierSummary?: Array<SupplierSummaryItem>;
}

export interface SupplierSummaryItem {
  supplierId?: number;
  supplierName?: string;
  currency?: string;
  totalAmount?: number;
  percentage?: number;
}
