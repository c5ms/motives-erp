import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialTransferScheduleDto {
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
  styleId?: number;
  style?: Partial<StyleDto>;
  stockId?: number | null;
  transferQty?: number;
  effectiveQty?: number;
  transferStatus?: string;
  originalFactoryId?: number;
  originalFactory?: Partial<FactoryDto>;
  receiveFactoryId?: number;
  receiveFactory?: Partial<FactoryDto>;
  stockTransferOrder?: {
    id: number;
    no?: string;
    status?: string;
  };
  productionMaterialRequestId?: number;
  productionMaterialRequest?: {
    id: number;
    factory?: Partial<FactoryDto>;
    bulkOrder?: Partial<BulkOrderDto>;
    bulkOrderNo?: string;
    productionDemandQty?: number;
    purchaseDemandQty?: number;
    receivedQty?: number;
  };
  currency?: string;
  unitPrice?: number;
  remark?: string;
}
