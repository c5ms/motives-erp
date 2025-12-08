import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import http from "@/application/common/http";
import type {CompanyProfileQuery} from "@/application/model/query/CompanyProfileQuery";
import type {CompanyProfileDto} from "@/application/model/dto/CompanyProfileDto";

const companyProfileApi = {
  query(params: CompanyProfileQuery, page: PageQuery) {
    return http.get<PageResult<CompanyProfileDto>>('companyProfile.query', {...params, ...page})
  },

  getById(id: number) {
    return http.get<CompanyProfileDto>(`companyProfile.getById?id=${id}`)
  },

  save(companyProfile: CompanyProfileDto) {
    return http.post<CompanyProfileDto>('companyProfile.save', companyProfile)
  },

  delete(id: number) {
    return http.post(`companyProfile.delete?id=${id}`)
  },

  submit(id: number) {
    return http.post<CompanyProfileDto>(`companyProfile.submit?id=${id}`)
  },

  enable(id: number) {
    return http.post<CompanyProfileDto>(`companyProfile.enable?id=${id}`)
  },

  disable(id: number) {
    return http.post<CompanyProfileDto>(`companyProfile.disable?id=${id}`)
  }
};

export default companyProfileApi;

