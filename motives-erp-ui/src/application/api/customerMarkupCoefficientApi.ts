import client from '@/framework/util/apiClient.ts';
import type { CustomerMarkupCoefficientDto } from '@/application/model/dto/CustomerMarkupCoefficientDto';
import type { CustomerMarkupCoefficientQuery } from '@/application/model/query/CustomerMarkupCoefficientQuery';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const customerMarkupCoefficientApi = {
  query(params: CustomerMarkupCoefficientQuery, page: PageQuery) {
    return client.get<PageResult<CustomerMarkupCoefficientDto>>('customerMarkupCoefficient.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<CustomerMarkupCoefficientDto>(`customerMarkupCoefficient.getById?id=${id}`);
  },

  save(dto: CustomerMarkupCoefficientDto) {
    return client.post<CustomerMarkupCoefficientDto>('customerMarkupCoefficient.save', dto);
  },

  delete(id: number) {
    return client.post(`customerMarkupCoefficient.delete?id=${id}`);
  },
};

export default customerMarkupCoefficientApi;