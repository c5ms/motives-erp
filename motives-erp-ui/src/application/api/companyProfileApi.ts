import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import http from "@/application/common/http";

export interface CompanyProfileQuery {
  name?: string;
  isDefault?: boolean;
  status?: string;
}

export interface CompanyProfile {
  id?: number;
  name?: string;
  nameEn?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  signingLocation?: string;
  phone?: string;
  fax?: string;
  contactPerson?: string;
  email?: string;
  bankName?: string;
  bankAddress?: string;
  swiftCode?: string;
  bankAccount?: string;
  status?: string;
}

class CompanyProfileApi {

  query(params: CompanyProfileQuery, page: PageQuery) {
    return http.get<PageResult<CompanyProfile>>('companyProfile.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<CompanyProfile>(`companyProfile.getById?id=${id}`)
  }

  save(companyProfile: CompanyProfile) {
    return http.post<CompanyProfile>('companyProfile.save', companyProfile)
  }

  delete(id: number) {
    return http.post(`companyProfile.delete?id=${id}`)
  }

  submit(id: number) {
    return http.post<CompanyProfile>(`companyProfile.submit?id=${id}`)
  }

  enable(id: number) {
    return http.post<CompanyProfile>(`companyProfile.enable?id=${id}`)
  }

  disable(id: number) {
    return http.post<CompanyProfile>(`companyProfile.disable?id=${id}`)
  }
}

export default new CompanyProfileApi();

