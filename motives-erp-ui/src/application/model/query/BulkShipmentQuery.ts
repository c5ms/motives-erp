export interface BulkShipmentQuery {
  no?: string;
  customerId?: number;
  invoiceNo?: string;
  status?: string;
  createAtStart?: string;
  createAtEnd?: string;
  productionScheduleId?: number;
  bulkOrderNo?: string;
  styleId?: number;
  isCost?: boolean;
}
