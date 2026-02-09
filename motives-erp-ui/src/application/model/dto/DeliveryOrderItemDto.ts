export default interface DeliveryOrderItemDto {
  id?: number;
  version?: number;
  deliveryOrderId?: number;
  bulkShipmentId?: number;
  deliveryRequestId?: number;
  deliveryRequestNo?: string;
  bulkShipmentNo?: string;
  invoiceNo?: string;
  productNames?: string[];
  styleNos?: string[];
  actualShipDate?: string;
  transportType?: string;
  incoterms?: string;
  quantity?: number;
  grossWeight?: number;
  netWeight?: number;
  boxes?: number;
  length?: number;
  width?: number;
  height?: number;
  volume?: number;
  remark?: string;
}
