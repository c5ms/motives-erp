export interface ScheduleAllocationItem {
  scheduleId?: number;
  productionMaterialRequestId?: number;
}

export interface StockTransferOrderConfirmCommand {
  scheduleAllocations?: Array<ScheduleAllocationItem>;
}