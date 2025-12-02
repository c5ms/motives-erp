import type {MaterialVo} from "../vo/MaterialVo";
import type {CustomerVo} from "../vo/CustomerVo";
import type {SalesOrderVo} from "../vo/SalesOrderVo";
import type {SalesOrderItemVo} from "../vo/SalesOrderItemVo";

export interface MaterialRequirementDto {
  id?: number;
  order?: SalesOrderVo;
  orderItem?: SalesOrderItemVo;
  orderMaterialId?: number;
  material?: MaterialVo;
  materialCategory?: string;
  customer?: CustomerVo;
  color?: string;
  size?: string;
  demandQty?: number;
  purchasedQty?: number;
  purchasableQty?: number;
  status?: string;
}

