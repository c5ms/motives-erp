export default interface ShipmentQuery {
  no?: string;
  bulkOrderId?: number;
  factoryId?: number;
  status?: string;
  shipmentDateFrom?: string;
  shipmentDateTo?: string;
}