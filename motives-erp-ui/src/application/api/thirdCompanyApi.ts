import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type { ThirdCompanyQuery } from "@/application/model/query/ThirdCompanyQuery";
import type { ThirdCompanyDto } from "@/application/model/dto/ThirdCompanyDto";

const thirdCompanyApi = {
  query(params: ThirdCompanyQuery, page: PageQuery) {
    return http.get<PageResult<ThirdCompanyDto>>('thirdCompany.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ThirdCompanyDto>(`thirdCompany.getById?id=${id}`)
  },

  save(thirdCompany: ThirdCompanyDto) {
    return http.post<ThirdCompanyDto>('thirdCompany.save', thirdCompany)
  },

  delete(id: number) {
    return http.post(`thirdCompany.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<ThirdCompanyDto>(`thirdCompany.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<ThirdCompanyDto>(`thirdCompany.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<ThirdCompanyDto>(`thirdCompany.disable?id=${id}`)
  }
};

export default thirdCompanyApi;
