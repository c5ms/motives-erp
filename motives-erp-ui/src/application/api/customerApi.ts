import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import {PartnerStatus} from "@/application/common/enums";

export interface CustomerQuery {
  code?: string;
  name?: string;
  status?: PartnerStatus;
  deleted?: boolean;
}

export interface CustomerContact {
  id?: number;
  contactName?: string;
  contactPhone?: string;
  contactFax?: string;
  contactEmail?: string;
  remark?: string;
}

export interface Customer {
  id?: number;
  version?: number;
  code?: string;
  developmentDate?: string | null;
  name?: string;
  nameEn?: string;
  shortName?: string;
  country?: string;
  address?: string;
  addressEn?: string;
  phone?: string;
  email?: string;
  establishmentDate?: string | null;
  remark?: string;
  paymentMethod?: string;
  accountPeriod?: number | null;
  paymentTerm?: string;
  bankName?: string;
  accountNumber?: string;
  swiftCode?: string;
  bankAddress?: string;
  isInsured?: boolean;
  insuranceBuyerCode?: string;
  insuranceRatio?: number | null;
  insuranceLimit?: number | null;
  status?: PartnerStatus;
  disableTime?: string | null;
  contacts?: CustomerContact[];
}

export interface CustomerVo {
  id?: number;
  code?: string;
  name?: string;
  shortName?: string;
}

class CustomerApi {

  query(params: CustomerQuery, page: PageQuery) {
    return http.get<PageResult<Customer>>("customer.query", {...params, ...page});
  }

  getById(id: number) {
    return http.get<Customer>(`customer.getById?id=${id}`);
  }

  save(customer: Customer) {
    return http.post<Customer>("customer.save", customer);
  }

  delete(id: number) {
    return http.post(`customer.delete?id=${id}`);
  }

  submit(id: number) {
    return http.post<Customer>(`customer.submit?id=${id}`);
  }


  enable(id: number) {
    return http.post<Customer>(`customer.enable?id=${id}`);
  }

  disable(id: number) {
    return http.post<Customer>(`customer.disable?id=${id}`);
  }

  list(params: CustomerQuery) {
    return http.get<Customer[]>("customer.list", params);
  }
}

export default new CustomerApi();
