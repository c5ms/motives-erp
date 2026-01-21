import type MaterialVo from "../vo/MaterialVo";
import type SupplierVo from "../vo/SupplierVo";
import type CustomerVo from "../vo/CustomerVo";

export default interface MaterialPriceDto {
  id?: number;
  materialId?: number;
  price?: number;
  specialPrice?: boolean;
  exclusive?: boolean;
  customerId?: number;
  status?: string;
  enabledDate?: string;
  registerDate?: string;
  material?: MaterialVo;
  supplier?: SupplierVo;
  customer?: CustomerVo;
}

