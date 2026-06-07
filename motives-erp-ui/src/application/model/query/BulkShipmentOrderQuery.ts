export interface BulkShipmentOrderQuery {
  no?: string;
  loadingNo?: string;
  companyId?: number;
  buyerType?: string;
  consigneeType?: string;
  finalCustomerId?: number;
  goodType?: string;
  businessMode?: string;
  status?: string;
  statuses?: string[];
  shipmentDateFrom?: string;
  shipmentDateTo?: string;
}
