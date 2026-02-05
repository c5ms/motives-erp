export default interface BulkShipmentQuery {
  no?: string;
  customerId?: number;
  invoiceNo?: string;
  type?: string;
  createAtStart?: string;
  createAtEnd?: string;
}

