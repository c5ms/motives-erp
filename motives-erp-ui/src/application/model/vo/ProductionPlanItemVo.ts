export default interface ProductionPlanItemVo {
  id?: number;
  type?: string;
  bulkOrderItemId?: number;
  demand?: number;
  scheduled?: number;
  produced?: number;
}
