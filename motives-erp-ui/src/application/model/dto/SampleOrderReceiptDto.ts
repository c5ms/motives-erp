export interface SampleOrderReceiptDto {
  id?: number;
  version?: number;
  no?: string;
  sampleOrderId?: number;
  receiptDate?: string | null;
  warehouse?: string | null;
  remark?: string | null;
  status?: string;
  quantity?: number | null;
  createAt?: string;
  updateAt?: string;
}
