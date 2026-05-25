import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface GarmentInvoiceCounterpartItemDto {
  id?: number;
  materialCostId?: number;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  factory?: Partial<FactoryDto>;
  company?: Partial<CompanyDto>;
  materialColor?: string;
  contractNo?: string;
  materialReceiptNo?: string;
  currency?: string;
  qty?: number;
  unitPrice?: number;
  counterpartAmount?: number;
  counterpartUnitPrice?: number;
  invoiceProgress?: string;
  invoicedAmount?: number;
  invoiceNos?: Array<string>;
  remark?: string;
}
