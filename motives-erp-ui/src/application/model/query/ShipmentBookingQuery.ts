export interface ShipmentBookingQuery {
  no?: string;
  customerId?: number;
  goodType?: string;
  status?: string;
  statuses?: string[];
  warehouseDateFrom?: string;
  warehouseDateTo?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
}