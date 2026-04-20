import client from '@/framework/util/apiClient.ts';
import type { ThirdCompanyQuery } from '@/application/model/query/ThirdCompanyQuery';
import type { ThirdCompanyDto } from '@/application/model/dto/ThirdCompanyDto';
import type { PageQuery, PageResult } from '@/framework/util/Query.ts';

const thirdCompanyApi = {
  query(params: ThirdCompanyQuery, page: PageQuery) {
    return client.get<PageResult<ThirdCompanyDto>>('thirdCompany.query', { ...params, ...page });
  },

  getById(id: number) {
    return client.get<ThirdCompanyDto>(`thirdCompany.getById?id=${id}`);
  },

  search(keyword: string) {
    return client.get<PageResult<ThirdCompanyDto>>('thirdCompany.search', { keyword: keyword || '' });
  },

  save(thirdCompany: ThirdCompanyDto) {
    return client.post<ThirdCompanyDto>('thirdCompany.save', thirdCompany);
  },

  delete(id: number) {
    return client.post(`thirdCompany.delete?id=${id}`);
  },

  submit(id: number) {
    return client.post<ThirdCompanyDto>(`thirdCompany.submit?id=${id}`);
  },

  enable(id: number) {
    return client.post<ThirdCompanyDto>(`thirdCompany.enable?id=${id}`);
  },

  disable(id: number) {
    return client.post<ThirdCompanyDto>(`thirdCompany.disable?id=${id}`);
  },
};

export default thirdCompanyApi;
