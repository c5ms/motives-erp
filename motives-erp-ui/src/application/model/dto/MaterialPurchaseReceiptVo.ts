import type { OrderNo } from "../common/OrderNo";

export interface MaterialPurchaseReceiptVo {
  id: number;
  no: OrderNo;
  batchDate: string;
  materialCategory: string;
  contractId: number;
  customerId: number;
  status: string;
  isSettled: boolean;
}