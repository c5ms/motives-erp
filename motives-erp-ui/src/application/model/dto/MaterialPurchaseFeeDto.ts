export interface MaterialPurchaseFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  purchaseContractId?: number;
  purchaseId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
}