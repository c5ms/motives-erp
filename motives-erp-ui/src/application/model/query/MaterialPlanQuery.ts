export default interface MaterialPlanQuery {
  customerId?: number;
  styleNo?: string;
  materialName?: string;
  bulkOrderId?: number;
  bulkOrderMaterialId?: number;
  purchaseCompleted?: boolean;
}
