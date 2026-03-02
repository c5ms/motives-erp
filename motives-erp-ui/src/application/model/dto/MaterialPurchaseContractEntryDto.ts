import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseContractEntryDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  purchaseContractId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  purchaseQuantity?: number;
  receivedQty?: number;
  returnedQty?: number;
  currency?: string;
  unitPrice?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  receiveFactory?: Partial<FactoryDto>;
  deliveryDate?: string;
}