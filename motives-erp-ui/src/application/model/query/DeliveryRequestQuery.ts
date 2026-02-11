export default interface DeliveryRequestQuery {
  no?: string;
  invoiceNo?: string;
  customerId?: number;
  portOfLoading?: string;
  portOfDestination?: string;
  shipDateFrom?: string;
  shipDateTo?: string;
  status?: string;
}
