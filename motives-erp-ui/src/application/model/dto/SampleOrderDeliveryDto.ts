export interface SampleOrderDeliveryDto {
  id?: number;
  version?: number;
  no?: string;
  sampleOrderId?: number;
  deliveryDate?: string | null;
  expressNo?: string | null;
  status?: string;
  quantity?: number | null;
  remark?: string | null;
  createAt?: string;
  updateAt?: string;
}
