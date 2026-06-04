export interface TransportOrderVo {
  id?: number;
  no?: string;
  companyId?: number;
  companyName?: string;
  customerId?: number;
  customerShortName?: string;
  customerName?: string;
  transportMode?: string;
  departurePlace?: string;
  destinationPlace?: string;
  departureDate?: string;
  arrivalDate?: string;
  status?: string;
}