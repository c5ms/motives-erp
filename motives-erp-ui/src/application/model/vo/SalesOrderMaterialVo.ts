import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";

export default interface SalesOrderMaterialVo {
  id?: number;
  category?: keyof typeof MaterialCategory;
  part?: string;
  subcategory?: string;
  specification?: string;
  composition?: string;
  consumption?: number;
  lossRate?: number;
  unit?: string;
  width?: string;
  gramWeight?: number;
}

