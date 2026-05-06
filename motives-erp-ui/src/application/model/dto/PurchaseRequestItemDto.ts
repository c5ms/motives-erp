import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto.ts';

export interface PurchaseRequestItemDto {
  id?: number;
  category?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  supplierId?: number;
  supplier?: Partial<SupplierDto>;
  quantity?: number;
  remark?: string;
}
