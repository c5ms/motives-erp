import type PurchaseContractVo from "./PurchaseContractVo";
import type CustomerVo from "./CustomerVo";

export default interface MaterialScheduleVo {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  customer?: CustomerVo;
  deliveryDate?: string;
  quantity?: number;
  scheduleQty?: number;
  currency?: string;
  unitPrice?: string;
  totalAmount?: number;
  purpose?: string;
  contractId?: number;
  contract?: PurchaseContractVo;
  status?: string;
  materialColor?: string;
  materialSize?: string;
  remark?: string;
  effectiveQty?: number;
}
