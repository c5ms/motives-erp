import type { MaterialDto } from '@/application/model/dto/MaterialDto.ts';

export type SampleMaterialRequestType = 'SAMPLE' | 'BULK';
export type MaterialCategory = 'FABRIC' | 'ACCESSORY';

export interface SampleMaterialRequestDto {
  id?: number;
  no?: string;
  sampleOrderId?: number;
  sampleOrderNo?: string;
  sampleBomId?: number;
  requestType?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  materialName?: string;
  materialCode?: string;
  category?: string;
  unit?: string;
  purchaseConsumption?: number;
  demandQty?: number;
  purchaseQty?: number;
  purchaseDiff?: number;
  isOverPurchase?: boolean;
  receivedQty?: number;
  supplierId?: number;
  supplierName?: string;
  unitPrice?: number;
  currency?: string;
  purchaseAmount?: number;
  expectedDate?: string;
  purchaseDate?: string;
  receivedDate?: string;
  purchaseStatus?: string;
  receiveStatus?: string;
  remark?: string;
}
