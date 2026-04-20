export interface MaterialPurchaseReceiptVo {
  id: number;
  no: string;
  batchDate: string;
  materialCategory: string;
  contractId: number;
  customerId: number;
  status: string;
  isSettled: boolean;
}
