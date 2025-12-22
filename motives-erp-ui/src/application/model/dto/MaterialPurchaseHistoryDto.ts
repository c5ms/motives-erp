import type SupplierMaterialVo from "../vo/SupplierMaterialVo";
import type SupplierVo from "../vo/SupplierVo";
import type SalesOrderVo from "../vo/SalesOrderVo";
import type SalesOrderItemVo from "../vo/SalesOrderItemVo";
import type {MaterialPurchaseOrderVo} from "../vo/MaterialPurchaseOrderVo";

export default interface MaterialPurchaseHistoryDto {
  id?: number;
  supplier?: SupplierVo;
  supplierMaterial?: SupplierMaterialVo;
  materialRequirementId?: number;
  materialPurchaseOrder?: MaterialPurchaseOrderVo;
  materialPurchaseItemId?: number;
  materialPurchaseDetailId?: number;
  salesOrderId?: number;
  salesOrder?: SalesOrderVo;
  salesOrderItemId?: number;
  salesOrderItem?: SalesOrderItemVo;
  quantity?: number;
  unitPrice?: number;
  purchaseType?: string;
  purpose?: string;
  currency?: string;
  contractNo?: string;
  customContractNo?: string;
  purchaseDate?: string;
}
