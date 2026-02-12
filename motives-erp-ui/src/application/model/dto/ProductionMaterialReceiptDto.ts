import type FactoryVo from "../vo/FactoryVo";
import type ProductionMaterialReceiptItemDto from "./ProductionMaterialReceiptItemDto";

export default interface ProductionMaterialReceiptDto {
  id?: number;
  version?: number;
  factoryId?: number;
  factory?: FactoryVo;
  receiveAddress?: string;
  no?: string;
  receiveDate?: string;
  receiver?: string;
  remark?: string;
  status?: string;
  items?: ProductionMaterialReceiptItemDto[];
  createAt?: string;
  updateAt?: string;
}
