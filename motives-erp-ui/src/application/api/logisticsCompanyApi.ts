import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

export interface LogisticsCompanyQuery {
  name?: string;
  shortName?: string;
  status?: string;
}

export interface LogisticsCompanyContact {
  id?: number;
  contactName?: string;
  contactPhone?: string;
  contactFax?: string;
  contactEmail?: string;
  remark?: string;
}

export interface LogisticsCompany {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  country?: string;
  region?: string;
  legalRepresentative?: string;
  registeredCapital?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  phone?: string;
  fax?: string;
  email?: string;
  bankName?: string;
  bankAddress?: string;
  swiftCode?: string;
  bankAccount?: string;
  remark?: string;
  status?: string;
  contacts?: LogisticsCompanyContact[];
}

class LogisticsCompanyApi {

  query(params: LogisticsCompanyQuery, page: PageQuery) {
    return http.get<PageResult<LogisticsCompany>>('logisticsCompany.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<LogisticsCompany>(`logisticsCompany.getById?id=${id}`)
  }

  save(logisticsCompany: LogisticsCompany) {
    return http.post<LogisticsCompany>('logisticsCompany.save', logisticsCompany)
  }

  delete(id: number) {
    return http.post(`logisticsCompany.delete?id=${id}`)
  }

  submit(id: number) {
    return http.post<LogisticsCompany>(`logisticsCompany.submit?id=${id}`)
  }

  enable(id: number) {
    return http.post<LogisticsCompany>(`logisticsCompany.enable?id=${id}`)
  }

  disable(id: number) {
    return http.post<LogisticsCompany>(`logisticsCompany.disable?id=${id}`)
  }
}

export default new LogisticsCompanyApi();

