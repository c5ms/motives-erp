import http from "@/application/common/http.ts";

export interface SalesOrder {
  id?: number;
  version?: number;
  orderNo?: string;
  orderDate?: string;
  styleNo?: string;
  orderType?: string;
  customerOrderNo?: string;
  customerOrderItemNo?: string;
  unitPrice?: number;
  deliveryDate?: string;
  customerId?: number;
  customerName?: string;
  productName?: string;
  status?: string;
  executionId?: number;
}

class SalesOrderApi {
  getById(id: number) {
    return http.get<SalesOrder>(`salesOrder.getById?id=${id}`)
  }
}

export default new SalesOrderApi();

