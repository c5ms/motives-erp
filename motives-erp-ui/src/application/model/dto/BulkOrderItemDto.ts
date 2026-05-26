export interface BulkOrderItemDto {
  id?: number;
  color?: string;
  size?: string;
  isSample?: boolean;
  originalQuantity?: number;
  additionalQuantity?: number;
  additionalRate?: number;
  totalQuantity?: number;

  deliveredQty?: number;
  remark?: string;
  sampleType?: string;
  deliveryDate?: string;
  isCharge?: boolean;
}
