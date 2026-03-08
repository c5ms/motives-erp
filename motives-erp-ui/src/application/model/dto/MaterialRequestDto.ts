import type { BulkMaterialDto } from '@/application/model/dto/BulkMaterialDto.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { MaterialRequestItemDto } from '@/application/model/dto/MaterialRequestItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialRequestDto {
  id?: number;
  version?: number;
  material?: Partial<MaterialDto>;
  supplier?: Partial<SupplierDto>;
  demandQty?: number;
  purchaseQty?: number;
  transferQty?: number;
  pendingQty?: number;
  bulkMaterial?: Partial<BulkMaterialDto>;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  isCompleted?: boolean;
  isCompletable?: boolean;
  purpose?: string;
  isCustomerSpecified?: boolean;
  items?: Array<MaterialRequestItemDto>;
}