export interface ExportDeclarationItem {
  id?: number;
  exportDeclarationId?: number;
  itemNo?: number;
  hsCode?: string;
  goodsName?: string;
  goodsNameEn?: string;
  goodsSpec?: string;
  declareQty?: number;
  declareUnit?: string;
  declarePrice?: number;
  declareTotalPrice?: number;
  currency?: string;
  originCountry?: string;
  finalCountry?: string;
  domesticSource?: string;
  exemptionMode?: string;
  composition?: string;
  materialShipmentId?: number;
  bulkShipmentId?: number;
  po?: string;
  poItem?: string;
}