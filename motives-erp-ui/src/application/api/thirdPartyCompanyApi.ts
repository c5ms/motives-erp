import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import type {ThirdPartyCompanyQuery} from "@/application/model/query/ThirdPartyCompanyQuery";
import type {ThirdPartyCompanyDto} from "@/application/model/dto/ThirdPartyCompanyDto";

const thirdPartyCompanyApi = {
  query(params: ThirdPartyCompanyQuery, page: PageQuery) {
    return http.get<PageResult<ThirdPartyCompanyDto>>('thirdPartyCompany.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<ThirdPartyCompanyDto>(`thirdPartyCompany.getById?id=${id}`)
  },

  save(thirdPartyCompany: ThirdPartyCompanyDto) {
    return http.post<ThirdPartyCompanyDto>('thirdPartyCompany.save', thirdPartyCompany)
  },

  delete(id: number) {
    return http.post(`thirdPartyCompany.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<ThirdPartyCompanyDto>(`thirdPartyCompany.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<ThirdPartyCompanyDto>(`thirdPartyCompany.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<ThirdPartyCompanyDto>(`thirdPartyCompany.disable?id=${id}`)
  }
};

export default thirdPartyCompanyApi;

