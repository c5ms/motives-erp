import type SupplierVo from "@/application/model/vo/SupplierVo.ts";

export default interface MaterialDevRecordDto {
  id?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  devCategory?: string;
  situationRemark?: string;
}
