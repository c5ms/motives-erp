export type MaterialLedgerBizType = 'SETTLEMENT' | 'SHIPMENT';
export type MaterialLedgerDirection = 'IN' | 'OUT';

export interface MaterialLedgerTransactionDto {
  id?: number;
  ledgerId?: number;
  bizType?: MaterialLedgerBizType;
  direction?: MaterialLedgerDirection;
  changeQty?: number;
  amount?: number;
  businessDate?: string;
  transactionTime?: string;
  receiptItemId?: number;
  shipmentMaterialCostId?: number;
}
