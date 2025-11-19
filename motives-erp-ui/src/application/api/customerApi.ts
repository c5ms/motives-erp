import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";

export type CustomerType = "DRAFT" | "ENABLED" | "DISABLED";

export interface CustomerQuery {
  customerCode?: string;
  customerName?: string;
  status?: CustomerType;
}

export interface CustomerContact {
  id?: number;
  contactName?: string;
  contactPhone?: string;
  contactFax?: string;
  contactEmail?: string;
}

export interface Customer {
  id?: number;
  version?: number;
  customerCode?: string;
  developmentDate?: string | null;
  customerName?: string;
  customerNameEn?: string;
  shortName?: string;
  regionId?: number | null;
  regionName?: string;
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
  status?: CustomerType;
  disableTime?: string | null;
  contacts?: CustomerContact[];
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

  toggleStatus(id: number) {
    return http.post<Customer>(`customer.toggleStatus?id=${id}`);
  }
}

export default new CustomerApi();
