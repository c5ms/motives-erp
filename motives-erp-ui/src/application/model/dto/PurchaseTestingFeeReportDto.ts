import type { PurchaseTestingFeeReportItemDto } from '@/application/model/dto/PurchaseTestingFeeReportItemDto';

export interface SupplierSummaryItem {
  supplierId?: number;
  supplierName?: string;
  currency?: string;
  totalAmount?: number;
  percentage?: number;
}

export interface PurchaseTestingFeeReportDto {
  items?: PurchaseTestingFeeReportItemDto[];
  summaryByCurrency?: Record<string, number>;
  supplierSummary?: SupplierSummaryItem[];
}