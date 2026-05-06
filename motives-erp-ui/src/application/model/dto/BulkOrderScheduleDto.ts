export interface BulkOrderScheduleDto {
  id?: number;
  factoryId?: number;
  factoryName?: string;
  status?: string;
  deliveryDate?: string;
  unitPrice?: number;
  currency?: string;
  contractId?: number;
  contractNo?: string;
  stockStatus?: string;
  quantity?: number;
  deliveredQty?: number;
  isCompleted?: boolean;
  deliveryStatus?: string;
}
