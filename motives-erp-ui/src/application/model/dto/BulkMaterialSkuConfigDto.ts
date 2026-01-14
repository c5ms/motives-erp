import type MaterialVo from "@/application/model/vo/MaterialVo.ts";

export default interface BulkMaterialSkuConfigDto {
  skuCode?: string;
  materialId?: number;
  material?:MaterialVo
}
