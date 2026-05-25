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
  materialCheckProgress?: string;
  quantity?: number;
  deliveredQty?: number;
  isCompleted?: boolean;
  deliveryProgress?: string;
}
