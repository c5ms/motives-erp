export default interface MaterialPlanQueryV2 {
  customerId?: number;
  styleNo?: string;
  materialName?: string;
  salesOrderId?: number;
  salesOrderMaterialId?: number;
  purchaseCompleted?: boolean;
}
