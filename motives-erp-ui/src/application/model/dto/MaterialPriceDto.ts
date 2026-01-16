import type MaterialVo from "../vo/MaterialVo";
import type SupplierVo from "../vo/SupplierVo";

export default interface MaterialPriceDto {
  id?: number;
  materialId?: number;
  price?: number;
  status?: string;
  enabledDate?: string;
  registerDate?: string;
  material?: MaterialVo;
  supplier?: SupplierVo;
}

