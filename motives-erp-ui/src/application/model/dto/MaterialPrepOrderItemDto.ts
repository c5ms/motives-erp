import type SupplierVo from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";

export default interface MaterialPrepOrderItemDto {
  id?: number;
  category?: string;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  quantity?: number | string;
  remark?: string;
}


