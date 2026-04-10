import type { MaterialDto } from "@/application/model/dto/MaterialDto";

export type VasBomItemStatus = 'DRAFT' | 'CONFIRMED' | 'CANCELED';

export interface VasBomItemDto {
  id?: number;
  version?: number;
  vasBomId?: number;
  skuCode?: string;
  materialId?: number;
  material?: Partial<MaterialDto>;
  status?: VasBomItemStatus;
  usageName?: string;
  quantity?: number;
  isPurchased?: boolean;
  remark?: string;
}