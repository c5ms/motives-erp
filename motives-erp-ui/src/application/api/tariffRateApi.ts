import client from '@/framework/util/apiClient.ts';
import type { TariffRateQuery } from '@/application/model/query/TariffRateQuery';
import type { TariffRateDto } from '@/application/model/dto/TariffRateDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const tariffRateApi = {
  query(params: TariffRateQuery, page: PageQuery) {
    return client.get<PageResult<TariffRateDto>>('tariffRate.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<TariffRateDto>(`tariffRate.getById?id=${id}`);
  },

  save(tariffRate: TariffRateDto) {
    return client.post<TariffRateDto>('tariffRate.save', tariffRate);
  },

  delete(id: number) {
    return client.post(`tariffRate.delete?id=${id}`);
  },
};

export default tariffRateApi;