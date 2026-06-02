export interface ShipmentBookingQuery {
  no?: string;
  companyId?: number;
  goodType?: string;
  status?: string;
  statuses?: string[];
  warehouseDateFrom?: string;
  warehouseDateTo?: string;
  shipmentDateFrom?: string;
  shipmentDateTo?: string;
}
