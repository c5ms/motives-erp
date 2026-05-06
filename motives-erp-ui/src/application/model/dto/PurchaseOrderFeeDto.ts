export interface PurchaseOrderFeeDto {
  id?: number;
  orderId?: number;
  feeType?: string;
  amount?: number;
  isSettled?: boolean;
  remark?: string;
}
