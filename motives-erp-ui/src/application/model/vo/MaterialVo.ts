import type SupplierVo from "@/application/model/vo/SupplierVo.ts";

export default interface MaterialVo {
  id?: number;
  name?: string;
  code?: string;
  category?: string;
  type?: string;
  path: string;
  source?: string;
  supplierId?: number;
  supplier?: SupplierVo;
  supplierMaterialNo?: string;
  internalMaterialNo?: string;
  customerMaterialNo?: string;
  customerId?: number;
  purchaseUnit?: string;
  purchaseCurrency?: string;
  baseUnit?: string;
  invoiceName?: string;
  customsName?: string;
  specification?: string;
  composition?: string;
  color?: string;
  width?: string;
  weight?: number;
  conversionRate?: number;
  remark?: string;
  status?: string;
}

