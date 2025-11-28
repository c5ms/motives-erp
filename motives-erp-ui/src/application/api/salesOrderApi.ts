import http from "@/application/common/http.ts";
import type {PageQuery, PageResult} from "@/framework/util/useApiClient.ts";
import {SalesOrderStatus} from "@/application/common/enums.ts";

export interface SalesOrderQuery {
  orderNo?: string;
  styleNo?: string;
  customerOrderNo?: string;
  customerId?: number;
  orderType?: string;
  status?: SalesOrderStatus;
}

export interface SalesOrderBudget {
  processingFee?: number | null;
  materialFee?: number | null;
  shippingFee?: number | null;
  managementFee?: number | null;
  totalFee?: number | null;
}

export interface SalesOrderItem {
  id?: number;
  color?: string;
  colorEn?: string;
  colorCode?: string;
  size?: string;
  quantity?: number;
}

export interface SalesOrder {
  id?: number;
  version?: number;
  orderNo?: string;
  orderDate?: string | null;
  styleNo?: string;
  orderType?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  budget?: SalesOrderBudget;
  unitPrice?: number | null;
  deliveryDate?: string | null;
  deliveryAddress?: string;
  image?: string;
  customerId?: number;
  customerName?: string;
  quotationId?: number | null;
  executionId?: number | null;
  productName?: string;
  currency?: string;
  firstSampleDeliveryDate?: string | null;
  shipSampleDeliveryDate?: string | null;
  shipSampleQuantity?: number | null;
  shipSampleRemark?: string;
  unit?: string;
  sizes?: string[];
  colors?: string[];
  totalQuantity?: number | null;
  season?: string;
  incoterms?: string;
  paymentMethod?: string;
  status?: SalesOrderStatus;
  remark?: string;
  items?: SalesOrderItem[];
}

class SalesOrderApi {

  query(params: SalesOrderQuery, page: PageQuery) {
    return http.get<PageResult<SalesOrder>>("salesOrder.query", {...params, ...page});
  }

  getById(id: number) {
    return http.get<SalesOrder>(`salesOrder.getById?id=${id}`);
  }

  save(salesOrder: SalesOrder) {
    return http.post<SalesOrder>("salesOrder.save", salesOrder);
  }

  delete(id: number) {
    return http.post(`salesOrder.delete?id=${id}`);
  }

  submit(id: number) {
    return http.post<SalesOrder>(`salesOrder.submit?id=${id}`);
  }
}

export default new SalesOrderApi();

