import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialRegisterOrderItemDto } from '@/application/model/dto/MaterialRegisterOrderItemDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialRegisterOrderDto {
  id?: number;
  version?: number;
  no?: string;
  status?: string;
  category?: string;
  type?: string;
  path?: string;
  nature?: string;
  supplierId?: number;
  customerId?: number;
  supplierArticle?: string;
  customerArticle?: string;
  isCustomerSpecified?: boolean;
  purchaseUnit?: string;
  purchaseCurrency?: string;
  baseUnit?: string;
  invoiceName?: string;
  technique?: string;
  construction?: string;
  density?: string;
  composition?: string;
  compositionEn?: string;
  invoiceNameEn?: string;
  weight?: number;
  conversionRate?: number;
  minimumOrderQuantity?: number;
  productionCycleDays?: number;
  remark?: string;
  items?: Array<MaterialRegisterOrderItemDto>;
  supplier?: Partial<SupplierDto>;
  customer?: Partial<CustomerDto>;
}
