export interface InvoiceQuery {
  invoiceNo?: string;
  buyName?: string;
  sellName?: string;
  /** 排除的发票 ID（本登记已选中的不出现在待选列表） */
  excludeIds?: number[];
  /** 按状态精确筛选，如 SUBMITTED */
  status?: string;
  /** 为 true 时仅返回余量大于 0 的发票 */
  surplusPositiveOnly?: boolean;
}

