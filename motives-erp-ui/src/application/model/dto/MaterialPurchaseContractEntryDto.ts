import type MaterialVo from "../vo/MaterialVo";
import type SupplierVo from "../vo/SupplierVo";
import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type FactoryVo from "../vo/FactoryVo.ts";
import type MaterialPrepOrderVo from "../vo/MaterialPrepOrderVo.ts";

export interface MaterialPurchaseContractEntryDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  materialId?: number;
  material?: MaterialVo;
  supplierId?: number;
  supplier?: SupplierVo;
  materialColor?: string;
  materialSize?: string;
  quantity?: number;
  unitPrice?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  preparationId?: number;
  preparation?: MaterialPrepOrderVo;
  deliveryDate?: string;
  unitLabel?: string;
  receiveFactory?: FactoryVo;
}

