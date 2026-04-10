import type { MaterialDto } from "@/application/model/dto/MaterialDto";

export type VasBomItemStatus = 'DRAFT' | 'CONFIRMED' | 'CANCELED';

export interface VasBomSkuDto {
  po?: string;
  garmentColor?: string;
  garmentSize?: string;
  totalQuantity?: number;
  bulkOrderItemIds?: number[];
  code?: string;
  configuredMaterials?: Array<{
    vasBomItemId?: number;
    materialId?: number;
    material?: MaterialDto;
    status?: VasBomItemStatus;
    usageName?: string;
    quantity?: number;
    isPurchased?: boolean;
    remark?: string;
  }>;
}

