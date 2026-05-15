export interface MaterialReceiptSaveCommand {
  id?: number;
  orderNo?: string;
  receiver?: string;
  batchDate?: string;
  isOwnTransport?: boolean;
  remark?: string;
}
