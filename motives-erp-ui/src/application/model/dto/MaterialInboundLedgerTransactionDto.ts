export interface MaterialInboundLedgerTransactionDto {
  id?: number;
  ledgerId?: number;
  bizType?: string;
  direction?: string;
  changeQty?: number;
  amount?: number;
  businessDate?: string;
  transactionTime?: string;
  materialBatchId?: number;
  shipmentMaterialCostId?: number;
}
