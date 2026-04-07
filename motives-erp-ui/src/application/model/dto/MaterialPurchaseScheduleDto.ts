import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseScheduleDto {
  id?: number;
  requestId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  materialId?: number;
  supplier?: Partial<SupplierDto>;
  material?: Partial<MaterialDto>;
  materialCategory?: string;
  isCustomerSpecified?: boolean;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  purchaseQuantity?: number;
  effectiveQty?: number;
  shippedQty?: number;
  unitPrice?: number;
  currency?: string;
  purchaseAmount?: number;
  purpose?: string;
  contract?: Partial<MaterialPurchaseContractDto>;
  status?: string;
  remark?: string;
  totalAmountWithTax?: number;
  contractTotalAmount?: number;
  taxAmount?: number;
}