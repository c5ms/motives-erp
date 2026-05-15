export interface MaterialReceiptQuery {
  no?: string;
  keyword?: string;
  status?: string;
  receiveStatus?: string;
  isSettled?: boolean;
  bulkOrderNo?: string;
  styleId?: number;
  supplierId?: number;
}
