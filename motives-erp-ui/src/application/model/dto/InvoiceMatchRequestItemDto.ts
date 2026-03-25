export interface InvoiceMatchRequestItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  settlementItemId?: number;
  invoiceId?: number;
  matchPrice?: number;
  matchQty?: number;
  matchAmount?: number;
  deductionType?: string;
  deductionRemark?: string;
  deductionAmount?: number;
}
