export interface BulkShipmentCostQuery {
  customerId?: number;
  styleId?: number;
  status?: string;
  createAtStart?: string;
  createAtEnd?: string;
}
