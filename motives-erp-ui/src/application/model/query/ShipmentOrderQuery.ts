export interface ShipmentOrderQuery {
  no?: string;
  loadingNo?: string;
  customerId?: number;
  goodType?: string;
  status?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
}
