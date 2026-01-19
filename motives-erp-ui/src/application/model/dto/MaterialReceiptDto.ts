import type FactoryVo from "../vo/FactoryVo";
import type MaterialReceiptItemDto from "./MaterialReceiptItemDto";

export default interface MaterialReceiptDto {
  id?: number;
  version?: number;
  type?: string;
  factoryId?: number;
  factory?: FactoryVo;
  receiveAddress?: string;
  no?: string;
  receiveDate?: string;
  receiver?: string;
  remark?: string;
  status?: string;
  items?: MaterialReceiptItemDto[];
  createAt?: string;
  updateAt?: string;
}
