import type FactoryVo from "../vo/FactoryVo";
import type PurchaseDeliveryNotesItemDto from "./PurchaseDeliveryNotesItemDto";

export default interface PurchaseDeliveryNotesDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  no?: string;
  destinationType?: string;
  factoryId?: number;
  factory?: FactoryVo;
  consignee?: string;
  deliveryDate?: string;
  address?: string;
  tel?: string;
  contact?: string;
  items?: PurchaseDeliveryNotesItemDto[];
  remark?: string;
  deliveryProgress?: string;
  status?: string;
}

