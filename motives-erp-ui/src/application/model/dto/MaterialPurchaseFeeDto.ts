export interface MaterialPurchaseFeeDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  purchaseContractId?: number;
  purchaseContractNo?: string;
  purchaseId?: number;
  currency?: string;
  feeType?: string;
  amount?: number;
  remark?: string;
}