import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";

export default interface BulkMaterialVo {
  id?: number;
  category?: keyof typeof MaterialCategory;
  part?: string;
  type?: string;
  specification?: string;
  composition?: string;
  consumption?: number;
  lossRate?: number;
  unit?: string;
  width?: string;
  gramWeight?: number;
}

