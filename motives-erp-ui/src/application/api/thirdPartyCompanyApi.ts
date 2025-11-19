import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

export interface ThirdPartyCompanyQuery {
  name?: string;
  status?: string;
}

export interface ThirdPartyCompany {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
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
  status?: string;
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

  existsName(name: string, id?: number) {
    return http.get<boolean>('thirdPartyCompany.existsName', {name, id})
  }

  existsShortName(shortName: string, id?: number) {
    return http.get<boolean>('thirdPartyCompany.existsShortName', {shortName, id})
  }

  submit(id: number) {
    return http.post<ThirdPartyCompany>(`thirdPartyCompany.submit?id=${id}`)
  }

  enable(id: number) {
    return http.post<ThirdPartyCompany>(`thirdPartyCompany.enable?id=${id}`)
  }

  disable(id: number) {
    return http.post<ThirdPartyCompany>(`thirdPartyCompany.disable?id=${id}`)
  }
}

export default new ThirdPartyCompanyApi();


