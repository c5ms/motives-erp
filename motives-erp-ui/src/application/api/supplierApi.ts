import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import {PartnerStatus} from "@/application/common/enums";

export interface SupplierQuery {
  supplierCode?: string;
  supplierName?: string;
  status?: PartnerStatus;
  isDisabled?: boolean;
}

export interface SupplierContact {
  id?: number;
  contactName?: string;
  contactPhone?: string;
  contactFax?: string;
  contactEmail?: string;
}

export interface Supplier {
  id?: number;
  version?: number;
  supplierCode?: string;
  supplierName?: string;
  supplierNameEn?: string;
  supplierShortName?: string;
  supplierType?: string;
  region?: string;
  supplierCategory?: string;
  supplierSource?: string;
  supplierNature?: string;
  legalRepresentative?: string;
  phone?: string;
  taxNo?: string;
  fax?: string;
  email?: string;
  address?: string;
  addressEn?: string;
  registerDate?: string;
  registeredCapital?: number;
  annualSales?: number;
  employeeNumber?: number;
  companyArea?: number;
  companyProfile?: string;
  cooperationMainCustomer?: string;
  ownedEquipment?: string;
  grsCertification?: string;
  paymentMethod?: string;
  swiftCode?: string;
  status?: PartnerStatus;
  isDisabled?: boolean;
  disabledDate?: string;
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

