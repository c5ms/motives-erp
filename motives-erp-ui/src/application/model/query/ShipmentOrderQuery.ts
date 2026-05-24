export interface ShipmentOrderQuery {
  no?: string;
  loadingNo?: string;
  customerId?: number;
  goodType?: string;
  status?: string;
  statuses?: string[];
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
}
