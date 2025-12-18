export interface ProductionContractItemDto {
  id?: number;
  version?: number;
  scheduleId: number;
  unitPrice?: number;
  currency?: string;
  quantity?: number;
  totalAmount?: number;
}
