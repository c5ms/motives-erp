import type PurchaseContractVo from "./PurchaseContractVo";

export interface MaterialScheduleVo {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  quantity?: number;
  deliveryDate?: string;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contract?: PurchaseContractVo;
  status?: string;
  materialColor?: string;
  materialSize?: string;
  remark?: string;
}

