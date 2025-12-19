export default interface ProductionPlanQuery {
  salesOrderId?: number;
  customerId?: number;
  styleNo?: string;
  scheduleCompleted?: boolean;
  productionCompleted?: boolean;
}
