import type { BulkMaterialSkuConfigDto } from '@/application/model/dto/BulkMaterialSkuConfigDto.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto.ts';

export interface BulkMaterialDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  category?: string;
  purpose?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  acquireType?: string;
  remark?: string;
  progress?: string;
  status?: string;
  quotationConsumption?: number;
  purchaseConsumption?: number;
  productionConsumption?: number;
  isSkuBased?: boolean;
  skuConfigs?: Array<BulkMaterialSkuConfigDto>;
  customerMaterialCode?: string;
  isCustomerSpecified?: boolean;
  bomId?: number;
  purchasePositionId?: number;
  purchasePosition?: Partial<PurchasePositionDto>;
}
