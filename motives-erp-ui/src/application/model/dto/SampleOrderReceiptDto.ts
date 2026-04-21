export interface SampleOrderReceiptDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  sampleOrderId?: number;
  receiptDate?: string;
  warehouse?: string;
  remark?: string;
  status?: string;
  quantity?: number;
}
