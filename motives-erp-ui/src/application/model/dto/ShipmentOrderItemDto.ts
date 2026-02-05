export default interface ShipmentOrderItemDto {
  id?: number;
  version?: number;
  shipmentOrderId?: number;
  bulkShipmentId?: number;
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
