export default interface ProductionPlanItemVo {
  id?: number;
  type?: string;
  salesOrderItemId?: number;
  demand?: number;
  scheduled?: number;
  produced?: number;
}
