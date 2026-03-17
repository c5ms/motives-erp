import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialTransferDto {
  id?: number;
  requestId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  /** 库存 v2 ID，调拨来源库存 */
  stockId?: number | null;
  transferQty?: number;
  effectiveQty?: number;
  receivedQty?: number;
  /** 调拨状态：ORDER_PENDING / ORDER_DRAFT / ORDER_EFFECTIVE */
  transferStatus?: string;
  originalFactoryId?: number;
  originalFactory?: Partial<FactoryDto>;
  receiveFactoryId?: number;
  receiveFactory?: Partial<FactoryDto>;
  currency?: string;
  unitPrice?: number;
  remark?: string;
}