import type FactoryVo from "../vo/FactoryVo";
import type CustomerVo from "../vo/CustomerVo";
import type FactoryMaterialRemainderDto from "./FactoryMaterialRemainderDto";
import type FactoryMaterialRemainderItemDto from "./FactoryMaterialRemainderItemDto";

export default interface FactoryMaterialRemainDto {
  id?: number;
  version?: number;
  factoryId?: number;
  factory?: FactoryVo;
  customerId?: number;
  customer?: CustomerVo;
  styleNo?: string;
  remark?: string;
  status?: string;
  remainders?: FactoryMaterialRemainderDto[];
  items?: FactoryMaterialRemainderItemDto[];
  bulkShipmentId?: number;
  bulkShipmentNo?: string;
  createAt?: string;
  updateAt?: string;
}

