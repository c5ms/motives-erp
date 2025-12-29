import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type {PurchaseContractItemFeeDto} from "@/application/model/dto/PurchaseContractItemFeeDto.ts";

export interface PurchaseContractItemDto {
  id?: number;
  version?: number;
  purchaseContractId?: number;
  scheduleId?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderVo;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  fees?: PurchaseContractItemFeeDto[];
  quantity?: number;
  price?: number;
  totalAmountWithTax?: number;
  totalAmount?: number;
  taxAmount?: number;
  extraFeeAmount?: number;
  deliveryDate?: string;
}

