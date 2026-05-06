export interface MaterialIntercompanyLedgerTransactionDto {
  id?: number;
  ledgerId?: number;
  direction?: string;
  bizType?: string;
  qty?: number;
  originalAmount?: number;
  markupAmount?: number;
  totalAmount?: number;
  businessDate?: string;
  transactionTime?: string;
  targetCompanyId?: number;
  deliveryRequestId?: number;
  materialShipmentId?: number;
}
