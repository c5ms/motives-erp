import type { FactoryVo } from "../vo/FactoryVo";
import type { InventoryTransferOrderItemDto } from "./InventoryTransferOrderItemDto";

export interface InventoryTransferOrderDto {
  id?: number;
  no?: string;
  type?: string;
  styleNo?: string;
  sourceFactoryId?: number;
  sourceFactory?: FactoryVo;
  targetFactoryId?: number;
  targetFactory?: FactoryVo;
  sourceLocationType?: string;
  quantity?: number;
  status?: string;
  remark?: string;
  items?: InventoryTransferOrderItemDto[];
  createAt?: string;
}
