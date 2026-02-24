import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseDto {
  id?: number;
  requestId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  materialId?: number;
  supplier?: Partial<SupplierDto>;
  material?: Partial<MaterialDto>;
  bulkOrder?: Partial<BulkOrderDto>;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
  customer?: Partial<CustomerDto>;
  scheduleQty?: number;
  effectiveQty?: number;
  receivedQty?: number;
  returnedQty?: number;
  isReceived?: boolean;
  unitPrice?: number;
  currency?: string;
  deliveryDate?: string;
  purpose?: string;
  totalAmount?: number;
  contractId?: number;
  contract?: Partial<MaterialPurchaseContractDto>;
  status?: string;
  remark?: string;
  materialColor?: string;
  materialSize?: string;
  receiveFactoryId?: number;
  receiveFactory?: Partial<FactoryDto>;
}