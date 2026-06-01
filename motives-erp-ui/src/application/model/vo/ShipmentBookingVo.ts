export interface ShipmentBookingVo {
  id?: number;
  no?: string;
  customerId?: number;
  customerShortName?: string;
  customerName?: string;
  goodType?: string;
  portOfLoading?: string;
  portOfDestination?: string;
  transportType?: string;
  containerType?: string;
  containerQuantity?: number;
  consignee?: string;
  warehouseDate?: string;
  warehouseNo?: string;
  warehouseAddress?: string;
  deliveryDate?: string;
  status?: string;
}