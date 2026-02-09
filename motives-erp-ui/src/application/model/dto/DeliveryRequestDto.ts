export default interface DeliveryRequestDto {
  id?: number;
  version?: number;
  deliveryType?: string;
  bulkShipmentId?: number;
  bulkShipmentNo?: string;
  invoiceNo?: string;
  deliveryOrderId?: number;
  status?: string;
  createAt?: string;
  updateAt?: string;
}
