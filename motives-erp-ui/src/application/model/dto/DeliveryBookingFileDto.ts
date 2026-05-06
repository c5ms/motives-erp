export interface DeliveryBookingFileDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  deliveryBookingId?: number;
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
