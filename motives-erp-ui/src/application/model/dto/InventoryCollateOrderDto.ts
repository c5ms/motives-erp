import type InventoryCollateOrderItemDto from "./InventoryCollateOrderItemDto";

export default interface InventoryCollateOrderDto {
  id?: number;
  no?: string;
  planStartDate?: string;
  planEndDate?: string;
  actualEndDate?: string;
  status?: string;
  remark?: string;
  items?: InventoryCollateOrderItemDto[];
  createAt?: string;
  updateAt?: string;
}
