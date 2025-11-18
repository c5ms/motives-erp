import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

export interface ThirdPartyCompanyQuery {
  fullName?: string;
  isDisabled?: boolean;
}

export interface ThirdPartyCompany {
  id?: number;
  version?: number;
  fullName?: string;
  fullNameEn?: string;
  shortName?: string;
  country?: string;
  region?: string;
  legalRepresentative?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  phone?: string;
  fax?: string;
  contactPerson?: string;
  email?: string;
  bankName?: string;
  bankAddress?: string;
  swiftCode?: string;
  bankAccount?: string;
  remarks?: string;
  isDisabled?: boolean;
}

class ThirdPartyCompanyApi {

  query(params: ThirdPartyCompanyQuery, page: PageQuery) {
    return http.get<PageResult<ThirdPartyCompany>>('thirdPartyCompany.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<ThirdPartyCompany>(`thirdPartyCompany.getById?id=${id}`)
  }

  save(thirdPartyCompany: ThirdPartyCompany) {
    return http.post<ThirdPartyCompany>('thirdPartyCompany.save', thirdPartyCompany)
  }

  delete(id: number) {
    return http.post(`thirdPartyCompany.delete?id=${id}`)
  }

  existsFullName(fullName: string, id?: number) {
    return http.get<boolean>('thirdPartyCompany.existsFullName', {fullName, id})
  }
}

export default new ThirdPartyCompanyApi();


