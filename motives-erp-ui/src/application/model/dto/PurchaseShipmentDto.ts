import type { FactoryVo } from "../vo/FactoryVo";
import type {PurchaseShipmentItemDto} from "./PurchaseShipmentItemDto";

export interface PurchaseShipmentDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  no?: string;
  destinationType?: string;
  factoryId?: number;
  factory?: FactoryVo;
  consignee?: string;
  shipmentDate?: string;
  address?: string;
  tel?: string;
  contact?: string;
  remark?: string;
  items?: PurchaseShipmentItemDto[];
  progress?: string;
  createAt?: string;
  updateAt?: string;
}

