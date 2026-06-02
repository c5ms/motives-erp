export interface ShipmentOrderQuery {
  no?: string;
  loadingNo?: string;
  companyId?: number;
  buyerType?: string;
  consigneeType?: string;
  goodType?: string;
  status?: string;
  statuses?: string[];
  shipmentDateFrom?: string;
  shipmentDateTo?: string;
}
