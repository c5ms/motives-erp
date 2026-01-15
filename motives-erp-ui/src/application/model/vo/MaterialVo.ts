export default interface MaterialVo {
  id?: number;
  name?: string;
  category?: string;
  type?: string;
  path: string;
  source?: string;
  supplierId?: number;
  supplierMaterialNo?: string;
  internalMaterialNo?: string;
  customerMaterialNo?: string;
  customerId?: number;
  purchaseUnit?: string;
  purchasePrice?: string;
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
  specialPrice?: boolean;
  status?: string;
}

