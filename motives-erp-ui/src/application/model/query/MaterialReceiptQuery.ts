export interface MaterialReceiptQuery {
  no?: string;
  keyword?: string;
  status?: string;
  isOwnTransport?: boolean;
  settlementProgress?: string;
  bulkOrderNo?: string;
  styleId?: number;
  supplierId?: number;
  receiveStatus?: string;
}
