import type { MaterialVo } from "@/application/model/vo/MaterialVo"

export interface BulkMaterialSkuConfigDto {
  skuCode?: string;
  materialId?: number;
  material?:MaterialVo
}
