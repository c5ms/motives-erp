export default interface DeliveryOrderBudgetDto {
  id?: number;
  version?: number;
  deliveryOrderId?: number;
  feeType?: string;
  currency?: string;
  expectedAmount?: number;
  remark?: string;
  status?: string;
}
