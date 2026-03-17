export interface BulkShipmentQuery {
  customerId?: number;
  invoiceNo?: string;
  status?: string;
  createAtStart?: string;
  createAtEnd?: string;
  productionScheduleId?: number;
  bulkOrderNo?: string;
  styleId?: number;
}