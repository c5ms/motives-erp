export interface StockQuery {
  materialId?: number;
  supplierId?: number;
  factoryId?: number;
  styleId?: number;
  bulkOrderNo?: string;
  materialCodeKeyword?: string;
  status?: string;
  locked?: boolean;
  stockTypes?: Array<string>;
  styleNoKeyword?: string;
  customerId?: number;
}
