export default interface BulkOrderItemDto {
  id?: number;
  isSample?: boolean;
  size?: string;
  originalQuantity?: number;
  cuttingQuantity?: number;
  cuttingRate?: number;
  totalQuantity?: number;
  remark?: string;
  name?: string;
  deliveryTime?: string | null;
  isCharge?: boolean;
}

