import type FactoryVo from "../vo/FactoryVo";
import type FactoryMaterialReturnItemDto from "./FactoryMaterialReturnItemDto";

export default interface FactoryMaterialReturnDto {
  id?: number;
  version?: number;
  no?: string;
  factoryId?: number;
  factory?: FactoryVo;
  verifyDate?: string;
  verifier?: string;
  remark?: string;
  status?: string;
  items?: FactoryMaterialReturnItemDto[];
  createAt?: string;
  updateAt?: string;
}
