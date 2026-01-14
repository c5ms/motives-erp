import type FactoryVo from "../vo/FactoryVo";
import type FactoryMaterialReceiptItemDto from "./FactoryMaterialReceiptItemDto";

export default interface FactoryMaterialReceiptDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  receiptDate?: string;
  receiver?: string;
  remark?: string;
  status?: string;
  items?: FactoryMaterialReceiptItemDto[];
  createAt?: string;
  updateAt?: string;
}
