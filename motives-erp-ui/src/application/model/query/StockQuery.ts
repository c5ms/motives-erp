export interface StockQuery {
  materialId?: number;
  supplierId?: number;
  factoryId?: number;
  styleId?: number;
  customerId?: number;
  bulkOrderNo?: string;
  materialCodeKeyword?: string;
  styleNoKeyword?: string;
  status?: string;
  locked?: boolean;
  stockTypes?: Array<string>;
}
