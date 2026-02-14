import type FactoryVo from "../vo/FactoryVo";
import type SupplierVo from "../vo/SupplierVo";
import type ProductionMaterialReceiptItemDto from "./ProductionMaterialReceiptItemDto";

export default interface ProductionMaterialReceiptDto {
  id?: number;
  version?: number;
  factoryId?: number;
  factory?: FactoryVo;
  supplierId?: number;
  supplier?: SupplierVo;
  materialCategory?: string;
  no?: string;
  receiveDate?: string;
  receiver?: string;
  remark?: string;
  status?: string;
  items?: ProductionMaterialReceiptItemDto[];
  createAt?: string;
  updateAt?: string;
}
