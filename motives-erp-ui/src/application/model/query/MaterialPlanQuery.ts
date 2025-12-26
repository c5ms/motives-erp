export default interface MaterialPlanQuery {
  customerId?: number;
  styleNo?: string;
  materialName?: string;
  salesOrderId?: number;
  salesOrderMaterialId?: number;
  purchaseCompleted?: boolean;
}
