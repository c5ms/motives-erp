export interface BulkOrderItemDto {
  id?: number;
  isSample?: boolean;
  size?: string;
  originalQuantity?: number;
  additionalQuantity?: number;
  additionalRate?: number;
  totalQuantity?: number;
  remark?: string;
  sampleType?: string;
  deliveryDate?: string;
  isCharge?: boolean;
}