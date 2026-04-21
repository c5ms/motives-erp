import client from '@/framework/util/apiClient.ts';
import type { CompanyQuery } from '@/application/model/query/CompanyQuery';
import type { CompanyDto } from '@/application/model/dto/CompanyDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const companyApi = {
  query(params: CompanyQuery, page: PageQuery) {
    return client.get<PageResult<CompanyDto>>('company.query', { ...params, ...page });
  },

  list(params: CompanyQuery) {
    return client.get<CompanyDto[]>('company.list', params);
  },

  getById(id: number) {
    return client.get<CompanyDto>(`company.getById?id=${id}`);
  },

  save(company: CompanyDto) {
    return client.post<CompanyDto>('company.save', company);
  },

  delete(id: number) {
    return client.post(`company.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<CompanyDto>(`company.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<CompanyDto>(`company.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<CompanyDto>(`company.disable?id=${id}`);
  },
};

export default companyApi;
