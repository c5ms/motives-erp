import type SalesOrderVo from "../vo/SalesOrderVo";
import type SupplierVo from "../vo/SupplierVo";
import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type MaterialScheduleItemDto from "./MaterialScheduleItemDto";

export default interface MaterialScheduleDto {
  id?: number;
  planId?: number;
  salesOrderId?: number;
  supplierId?: number;
  supplier?: SupplierVo;
  salesOrder?: SalesOrderVo;
  quantity?: number;
  deliveryDate?: string;
  unitPrice?: number;
  currency?: string;
  supplierMaterialId?: number;
  supplierMaterial?: SupplierMaterialVo;
  itemLevel?: boolean;
  supplierMaterialColor?: string;
  totalAmount?: number;
  purchaseOrderId?: number;
  purchaseOrderNo?: string;
  ordered?: boolean;
  items?: MaterialScheduleItemDto[];
}
