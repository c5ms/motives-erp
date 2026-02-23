import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import http from "@/application/common/http";
import type { CompanyQuery } from "@/application/model/query/CompanyQuery";
import type { CompanyDto } from "@/application/model/dto/CompanyDto";

const companyApi = {
  query(params: CompanyQuery, page: PageQuery) {
    return http.get<PageResult<CompanyDto>>('company.query', {...params, ...page})
  },

  list(params: CompanyQuery) {
    return http.get<CompanyDto[]>("company.list", params);
  },

  getById(id: number) {
    return http.get<CompanyDto>(`company.getById?id=${id}`)
  },

  save(company: CompanyDto) {
    return http.post<CompanyDto>('company.save', company)
  },

  delete(id: number) {
    return http.post(`company.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<CompanyDto>(`company.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<CompanyDto>(`company.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<CompanyDto>(`company.disable?id=${id}`)
  }
};

export default companyApi;
