export default interface BulkOrderSampleDto {
  id?: number;
  name?: string;
  deliveryTime?: string | null;
  remark?: string;
  color?: string;
  size?: string;
  originalQuantity?: number;
  isCharge?: boolean;
}


