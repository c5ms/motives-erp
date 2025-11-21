import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import {PartnerStatus} from "@/application/common/enums";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  country?: string;
  region?: string;
  type?: string;
  isOversea?: boolean;
  importExportRight?: boolean;
  status?: PartnerStatus;
}

export interface FactoryContact {
  id?: number;
  contactName?: string;
  contactPhone?: string;
  contactFax?: string;
  contactEmail?: string;
  contactRemark?: string;
}

export interface Factory {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  address?: string;
  addressEn?: string;
  country?: string;
  region?: string;
  legalRepresentative?: string;
  phone?: string;
  fax?: string;
  email?: string;
  unifiedCode?: string;
  paymentMethod?: string;
  type?: string;
  cooperationDate?: string;
  remark?: string;
  bank?: string;
  bankAddress?: string;
  bankAccount?: string;
  swiftCode?: string;
  isOversea?: boolean;
  importExportRight?: boolean;
  paymentTerm?: number;
  status?: PartnerStatus;
  contacts?: FactoryContact[];
}

class FactoryApi {

  query(params: FactoryQuery, page: PageQuery) {
    return http.get<PageResult<Factory>>('factory.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<Factory>(`factory.getById?id=${id}`)
  }

  save(factory: Factory) {
    return http.post<Factory>('factory.save', factory)
  }

  delete(id: number) {
    return http.post(`factory.delete?id=${id}`)
  }

  disable(id: number) {
    return http.post<Factory>(`factory.disable?id=${id}`)
  }

  enable(id: number) {
    return http.post<Factory>(`factory.enable?id=${id}`)
  }

  submit(id: number) {
    return http.post<Factory>(`factory.submit?id=${id}`)
  }
}

export default new FactoryApi();

