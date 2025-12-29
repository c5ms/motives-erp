import type BulkOrderVo from "../vo/BulkOrderVo.ts";
import type SupplierVo from "../vo/SupplierVo";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type MaterialScheduleItemDto from "./MaterialScheduleItemDto";

export default interface MaterialScheduleDto {
  id?: number;
  planId?: number;
  bulkOrderId?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  bulkOrder?: BulkOrderVo;
  quantity?: number;
  deliveryDate?: string;
  unitPrice?: number;
  currency?: string;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  itemLevel?: boolean;
  supplierMaterialColor?: string;
  supplierMaterialSize?: string;
  totalAmount?: number;
  contractId?: number;
  contractNo?: string;
  contracted?: boolean;
  materialCategory?: string;
  items?: MaterialScheduleItemDto[];
}
