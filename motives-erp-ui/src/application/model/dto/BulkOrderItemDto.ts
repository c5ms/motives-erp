export default interface BulkOrderItemDto {
  id?: number;
  size?: string;
  originalQuantity?: number;
  cuttingQuantity?: number;
  cuttingRate?: number;
  totalQuantity?: number;
  remark?: string;
}

