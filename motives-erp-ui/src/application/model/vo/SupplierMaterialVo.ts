export default interface SupplierMaterialVo {
  id?: number;
  name?: string;
  category?: string;
  type?: string;
  materialId?: number;
  supplierId?: number;
  supplierProductNo?: string;
  internalProductNo?: string;
  unit?: string;
  invoiceName?: string;
  customsName?: string;
  specification?: string;
  composition?: string;
  color?: string;
  width?: string;
  gramWeight?: number;
  conversionRate?: number;
  status?: string;
}
