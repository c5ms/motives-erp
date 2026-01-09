import type SupplierVo from "../vo/SupplierVo";
import type MaterialVo from "../vo/MaterialVo";

export default interface MaterialPreparationItemDto {
  id?: number;
  category?: string;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  color?: string;
  size?: string;
  quantity?: number | string;
  remark?: string;
}


