export interface StockTransferOrderConfirmCommand {
  scheduleAllocations?: Array<ScheduleAllocationItem>;
}

export interface ScheduleAllocationItem {
  scheduleId?: number;
  productionMaterialRequestId?: number;
}
