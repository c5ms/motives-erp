import type FactoryVo  from "../vo/FactoryVo";
import type MaterialPurchaseOrderVo  from "../vo/MaterialPurchaseOrderVo";
import type MaterialDeliveryNotesItemDto  from "./MaterialDeliveryNotesItemDto";

export default interface MaterialDeliveryNotesDto {
  id?: number;
  version?: number;
  materialPurchaseOrderId?: number;
  materialPurchaseOrder?: MaterialPurchaseOrderVo;
  no?: string;
  destinationType?: string;
  factoryId?: number;
  factory?: FactoryVo;
  consignee?: string;
  deliveryDate?: string;
  address?: string;
  tel?: string;
  contact?: string;
  items?: MaterialDeliveryNotesItemDto[];
  remark?: string;
  deliveryProgress?: string;
  status?: string;
}

