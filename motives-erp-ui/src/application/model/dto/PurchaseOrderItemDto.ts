import type {MaterialRequirementVo} from "../vo/MaterialRequirementVo";
import type {MaterialVo} from "../vo/MaterialVo";
import type {SupplierVo} from "../vo/SupplierVo";
import type {SupplierMaterialVo} from "../vo/SupplierMaterialVo";
import type {SalesOrderVo} from "@/application/model/vo/SalesOrderVo.ts";
import type {SalesOrderItemVo} from "@/application/model/vo/SalesOrderItemVo.ts";

export interface PurchaseOrderItemDto {
  id?: number;
  requirement?: MaterialRequirementVo;
  material?: MaterialVo;
  supplier?: SupplierVo;
  supplierMaterial?: SupplierMaterialVo;
  salesOrder?:SalesOrderVo;
  salesOrderItem?: SalesOrderItemVo;
  quantity?: number;
  unitPrice?: number;
  amount?: number;
  type?: string;
  remark?: string;
}
