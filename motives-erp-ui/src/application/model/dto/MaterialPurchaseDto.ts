import type { BulkOrderVo } from "../vo/BulkOrderVo"
import type { SupplierVo } from "../vo/SupplierVo";
import type { MaterialVo } from "../vo/MaterialVo";
import type { MaterialPurchaseContractVo } from "../vo/MaterialPurchaseContractVo"
import type { CustomerVo } from "../vo/CustomerVo";
import type { MaterialPurchaseOrderVo } from "../vo/MaterialPurchaseOrderVo"
import type { FactoryVo } from "../vo/FactoryVo";

export interface MaterialPurchaseDto {
  id?: number;
  requestId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  materialId?: number;
  supplier?: SupplierVo;
  material?: MaterialVo;
  bulkOrder?: BulkOrderVo;
  purchaseOrder?: MaterialPurchaseOrderVo;
  customer?: CustomerVo;
  purpose?: string;
  scheduleQty?: number;
  unitPrice?: number;
  deliveryDate?: string;
  currency?: string;
  totalAmount?: number;
  contractId?: number;
  contract?: MaterialPurchaseContractVo;
  status?: string;
  remark?: string;
  receiveFactoryId?: number;
  receiveFactory?: FactoryVo;
  effectiveQty?: number;
  receivedQty?: number;
  returnedQty?: number;
  isReceived?: boolean;
}
