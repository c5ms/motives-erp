export interface LogisticsAcceptanceFileDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  logisticsAcceptanceId?: number;
  fileId?: number;
  fileName?: string;
  goodType?: string;
  groupInvoiceNo?: string;
  groupSplitLabel?: string;
  groupEmlHeadId?: number;
  groupEmlNo?: string;
  remark?: string;
  invoiceNo?: string;
}
