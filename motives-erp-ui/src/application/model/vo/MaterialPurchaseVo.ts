import type MaterialPurchaseContractVo from "./MaterialPurchaseContractVo.ts";
import type CustomerVo from "./CustomerVo";

export default interface MaterialPurchaseVo {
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
  contract?: MaterialPurchaseContractVo;
  status?: string;
  materialColor?: string;
  materialSize?: string;
  remark?: string;
  effectiveQty?: number;
}
