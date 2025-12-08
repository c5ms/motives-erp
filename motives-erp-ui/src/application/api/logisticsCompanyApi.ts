import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {LogisticsCompanyQuery} from "@/application/model/query/LogisticsCompanyQuery";
import type {LogisticsCompanyDto} from "@/application/model/dto/LogisticsCompanyDto";

const logisticsCompanyApi = {
  query(params: LogisticsCompanyQuery, page: PageQuery) {
    return http.get<PageResult<LogisticsCompanyDto>>('logisticsCompany.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<LogisticsCompanyDto>(`logisticsCompany.getById?id=${id}`)
  },

  save(logisticsCompany: LogisticsCompanyDto) {
    return http.post<LogisticsCompanyDto>('logisticsCompany.save', logisticsCompany)
  },

  delete(id: number) {
    return http.post(`logisticsCompany.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<LogisticsCompanyDto>(`logisticsCompany.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<LogisticsCompanyDto>(`logisticsCompany.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<LogisticsCompanyDto>(`logisticsCompany.disable?id=${id}`)
  }
};

export default logisticsCompanyApi;

