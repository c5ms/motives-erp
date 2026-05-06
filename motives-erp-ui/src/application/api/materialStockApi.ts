import client from '@/framework/util/apiClient.ts';
import type { StockQuery } from '@/application/model/query/StockQuery';
import type { StockDto } from '@/application/model/dto/StockDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const materialStockApi = {
  query(params: StockQuery, page: PageQuery) {
    return client.get<PageResult<StockDto>>('materialStock.query', { ...params, ...page });
  },
};

export default materialStockApi;
