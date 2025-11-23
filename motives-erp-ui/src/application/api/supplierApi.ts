import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import {PartnerStatus} from "@/application/common/enums";

export interface SupplierQuery {
  name?: string;
  shortName?: string;
  isFabric?: boolean;
  isAccessory?: boolean;
  country?: string;
  region?: string;
  category?: string;
  source?: string;
  nature?: string;
  isGrsCertification?: boolean;
  isOversea?: boolean;
  status?: PartnerStatus;
}

export interface SupplierContact {
  id?: number;
  contactName?: string;
  contactPhone?: string;
  contactFax?: string;
  contactEmail?: string;
  contactRemark?: string;
}

export interface Supplier {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  isFabric?: boolean;
  isAccessory?: boolean;
  country?: string;
  region?: string;
  category?: string;
  source?: string;
  nature?: string;
  legalRepresentative?: string;
  phone?: string;
  fax?: string;
  email?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  registerDate?: string;
  registeredCapital?: number;
  annualSales?: number;
  employeeNumber?: number;
  companyArea?: number;
  remark?: string;
  isGrsCertification?: boolean;
  isOversea?: boolean;
  paymentMethod?: string;
  swiftCode?: string;
  status?: PartnerStatus;
  contacts?: SupplierContact[];
}

class SupplierApi {

  query(params: SupplierQuery, page: PageQuery) {
    return http.get<PageResult<Supplier>>('supplier.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<Supplier>(`supplier.getById?id=${id}`)
  }

  save(supplier: Supplier) {
    return http.post<Supplier>('supplier.save', supplier)
  }

  delete(id: number) {
    return http.post(`supplier.delete?id=${id}`)
  }

  disable(id: number) {
    return http.post<Supplier>(`supplier.disable?id=${id}`)
  }

  enable(id: number) {
    return http.post<Supplier>(`supplier.enable?id=${id}`)
  }

  submit(id: number) {
    return http.post<Supplier>(`supplier.submit?id=${id}`)
  }
}

export default new SupplierApi();

