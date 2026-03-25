export interface InvoiceQuery {
  invoiceNo?: string;
  buyName?: string;
  sellName?: string;
  /** 排除的发票 ID（本登记已选中的不出现在待选列表） */
  excludeIds?: number[];
}

