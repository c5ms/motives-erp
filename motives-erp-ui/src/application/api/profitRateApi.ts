import client from '@/framework/util/apiClient.ts';
import type { ProfitRateDto } from '@/application/model/dto/ProfitRateDto';
import type { ProfitRateQuery } from '@/application/model/query/ProfitRateQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const profitRateApi = {
  query(params: ProfitRateQuery, page: PageQuery) {
    return client.get<PageResult<ProfitRateDto>>('profitRate.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<ProfitRateDto>(`profitRate.getById?id=${id}`);
  },

  save(dto: ProfitRateDto) {
    return client.post<ProfitRateDto>('profitRate.save', dto);
  },

  delete(id: number) {
    return client.post(`profitRate.delete?id=${id}`);
  },
};

export default profitRateApi;