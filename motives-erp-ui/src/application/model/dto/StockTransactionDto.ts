export interface StockTransactionDto {
  id?: number;
  direction?: string;
  operation?: string;
  changeQty?: number;
  transactionTime?: string;
  businessDate?: string;
}
