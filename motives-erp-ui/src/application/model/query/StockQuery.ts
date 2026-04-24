export interface StockQuery {
  materialId?: number;
  supplierId?: number;
  factoryId?: number;
  styleId?: number;
  bulkOrderNo?: string;
  customerId?: number;
  /** 物料品号/编码关键字，模糊匹配 */
  materialCodeKeyword?: string;
  status?: string;
  locked?: boolean;
  /** 物料库存类型筛选（单选）；请求时转为 stockTypes */
  stockType?: string;
  /** 后端 Spring：多值参数 stockTypes= */
  stockTypes?: string[];
}
