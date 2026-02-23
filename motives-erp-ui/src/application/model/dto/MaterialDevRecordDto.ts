import type { SupplierVo } from "@/application/model/vo/SupplierVo"

export interface MaterialDevRecordDto {
  id?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  devCategory?: string;
  situationRemark?: string;
}
