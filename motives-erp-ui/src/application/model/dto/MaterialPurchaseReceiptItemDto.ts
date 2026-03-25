import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto.ts';
import type { MaterialPurchaseScheduleDto } from '@/application/model/dto/MaterialPurchaseScheduleDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface MaterialPurchaseReceiptItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  purchaseId?: number;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  receiveFactoryId?: number;
  receiveFactory?: Partial<FactoryDto>;
  receiveQty?: number;
  bookQty?: number;
  postedQty?: number;
  /** 合同单价（收料时从采购计划快照） */
  contractUnitPrice?: number;
  costPrice?: number;
  returnedQty?: number;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  bulkMaterialId?: number;
  remark?: string;
  isFinal?: boolean;
  purchaseSchedule?: Partial<MaterialPurchaseScheduleDto>;
  purchaseOrderId?: number;
  purchaseOrder?: Partial<MaterialPurchaseOrderDto>;
}