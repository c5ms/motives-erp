export default interface ProductionPlanQuery {
  bulkOrderId?: number;
  customerId?: number;
  styleNo?: string;
  scheduleCompleted?: boolean;
  productionCompleted?: boolean;
}
