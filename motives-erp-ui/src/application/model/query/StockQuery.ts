export interface StockQuery {
  materialId?: number;
  supplierId?: number;
  factoryId?: number;
  styleId?: number;
  bulkOrderNo?: string;
  /** 物料品号/编码关键字，模糊匹配 */
  materialCodeKeyword?: string;
  status?: string;
  locked?: boolean;
}
