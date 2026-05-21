export interface CustomsAcceptanceFileDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customsAcceptanceId?: number;
  goodType?: string;
  groupInvoiceNo?: string;
  groupSplitLabel?: string;
  groupEmlHeadId?: number;
  groupEmlNo?: string;
  remark?: string;
  invoiceNo?: string;
}
