import http from "@/application/common/http";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient";
import {QuotationStatus} from "@/application/common/enums";

export interface QuotationQuery {
  no?: string;
  customerId?: number;
  season?: string;
  styleNo?: string;
  productName?: string;
  status?: QuotationStatus;
}

export interface QuotationItem {
  id?: number;
  version?: number;
  color?: string;
  quantity?: number;
  unitCost?: number;
  unitPrice?: number;
  gp?: number;
  currency?: string;
  isReturn?: boolean;
  incoterms?: string;
}

export interface Quotation {
  id?: number;
  version?: number;
  no?: string;
  departmentId?: number;
  customerId?: number;
  customerName?: string;
  season?: string;
  styleNo?: string;
  productName?: string;
  attachment?: string;
  remark?: string;
  quotationRound?: number;
  status?: QuotationStatus;
  items?: QuotationItem[];
}

class QuotationApi {

  query(params: QuotationQuery, page: PageQuery) {
    return http.get<PageResult<Quotation>>('quotation.query', {...params, ...page})
  }

  getById(id: number) {
    return http.get<Quotation>(`quotation.getById?id=${id}`)
  }

  save(quotation: Quotation) {
    return http.post<Quotation>('quotation.save', quotation)
  }

  delete(id: number) {
    return http.post(`quotation.delete?id=${id}`)
  }

  disable(id: number) {
    return http.post<Quotation>(`quotation.disable?id=${id}`)
  }

  enable(id: number) {
    return http.post<Quotation>(`quotation.enable?id=${id}`)
  }

  submit(id: number) {
    return http.post<Quotation>(`quotation.submit?id=${id}`)
  }
}

export default new QuotationApi();

