import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface AvailableShipmentDto {
  id?: number;
  no?: string;
  invoiceNo?: string;
  shipDate?: string;
  customer?: Partial<CustomerDto>;
  style?: Partial<StyleDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  outboundFactory?: Partial<FactoryDto>;
  takingFactory?: Partial<FactoryDto>;
  shipQuantity?: number;
  shippingUnitPrice?: number;
  totalAmount?: number;
  settledAmount?: number;
  totalFeeAmount?: number;
  materialCostUsd?: number;
  materialCostCny?: number;
  materialCounterpartStatus?: string;
  garmentInvoiceStatus?: string;
  isSettled?: boolean;
  isCost?: boolean;
}
