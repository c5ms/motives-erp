export interface MaterialPurchaseContractFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  purchaseContractId?: number;
  purchaseContractItemId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
}