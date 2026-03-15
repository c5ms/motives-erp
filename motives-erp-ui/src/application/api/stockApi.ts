import client from '@/framework/util/apiClient.ts';
import type { StockQuery } from '@/application/model/query/StockQuery.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import type { StockTransactionDto } from '@/application/model/dto/StockTransactionDto.ts';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const stockApi = {
  queryBulkMaterial(params: StockQuery, page: PageQuery) {
    return client.get<PageResult<StockDto>>('stock.queryBulkMaterial', { ...params, ...page });
  },

  queryMaterial(params: StockQuery, page: PageQuery) {
    return client.get<PageResult<StockDto>>('stock.queryMaterial', { ...params, ...page });
  },

  querySampleGarment(params: StockQuery, page: PageQuery) {
    return client.get<PageResult<StockDto>>('stock.querySampleGarment', { ...params, ...page });
  },

  queryGarment(params: StockQuery, page: PageQuery) {
    return client.get<PageResult<StockDto>>('stock.queryGarment', { ...params, ...page });
  },

  queryForSelect(params: StockQuery, page: PageQuery) {
    return client.get<PageResult<StockDto>>('stock.queryForSelect', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<StockDto>(`stock.getById?id=${id}`);
  },

  listTransactions(stockId: number) {
    return client.get<StockTransactionDto[]>(`stock.listTransactions?stockId=${stockId}`);
  }
};

export default stockApi;
