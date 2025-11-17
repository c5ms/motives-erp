import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

export interface CompanyProfileQuery {
  nameCn?: string;
  isDefault?: boolean;
}

export interface CompanyProfile {
  id?: number;
  version?: number;
  nameCn?: string;
  nameEn?: string;
  unifiedCode?: string;
  addressCn?: string;
  addressEn?: string;
  signingLocation?: string;
  phone?: string;
  fax?: string;
  contactPerson?: string;
  website?: string;
  email?: string;
  bankName?: string;
  bankAddress?: string;
  swiftCode?: string;
  bankAccount?: string;
  useContractSeal?: boolean;
  useExportContractSeal?: boolean;
  useCustomsSeal?: boolean;
  contractSealImage?: string;
  exportContractSealImage?: string;
  customsSealImage?: string;
  isDefault?: boolean;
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

  setAsDefault(id: number) {
    return http.post<CompanyProfile>(`companyProfile.setAsDefault?id=${id}`)
  }
}

export default new CompanyProfileApi();

