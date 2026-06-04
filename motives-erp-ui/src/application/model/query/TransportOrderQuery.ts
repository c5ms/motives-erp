export interface TransportOrderQuery {
  no?: string;
  companyId?: number;
  customerId?: number;
  status?: string;
  statuses?: string[];
  departureDateFrom?: string;
  departureDateTo?: string;
}