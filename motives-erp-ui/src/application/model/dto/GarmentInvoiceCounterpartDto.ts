import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { GarmentInvoiceCounterpartItemDto } from '@/application/model/dto/GarmentInvoiceCounterpartItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface GarmentInvoiceCounterpartDto {
  id?: number;
  no?: string;
  shipmentId?: number;
  shipmentNo?: string;
  invoiceNo?: string;
  shipDate?: string;
  shipQuantity?: number;
  settledQty?: number;
  settledUnitPrice?: number;
  totalFeeAmount?: number;
  company?: Partial<CompanyDto>;
  outboundFactory?: Partial<FactoryDto>;
  customer?: Partial<CustomerDto>;
  style?: Partial<StyleDto>;
  status?: string;
  materialTotalAmount?: number;
  processingAmount?: number;
  counterpartAmount?: number;
  differenceAmount?: number;
  counterpartDate?: string;
  operator?: string;
  remark?: string;
  items?: Array<GarmentInvoiceCounterpartItemDto>;
  canEdit?: boolean;
  canSubmit?: boolean;
  canRevoke?: boolean;
  canDelete?: boolean;
  totalInvoiceStatus?: string;
  invoicedItemCount?: number;
  uninvoicedItemCount?: number;
}
