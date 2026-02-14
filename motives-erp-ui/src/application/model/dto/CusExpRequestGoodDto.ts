import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import type FactoryVo from "@/application/model/vo/FactoryVo.ts";

export default interface CusExpRequestGoodDto {
  id?: number;
  bulkShipmentId?: number;
  elementSeq?: number;
  customerId?: number;
  customerVo?: CustomerVo;
  customsCompany?: string;
  domesticSource?: string;
  warehouseNo?: string;
  factoryId?: number;
  factoryVo?: FactoryVo;
  rollOrBoxNo?: string;
  customsQuantity?: number;
  packingMethod?: string;
  boxCount?: number;
  netWeight?: number;
  grossWeight?: number;
  totalVolume?: number;
  unit?: string;
  hsCode?: string;
  customsProductName?: string;
  englishProductName?: string;
  purchaseMethod?: string;
  paymentMethod?: string;
  exportUnitPrice?: number;
  exportTotalAmount?: number;
  exportRebateRate?: number;
  englishUnit?: string;
  exportUsdUnitPrice?: number;
  exportUsdAmount?: number;
  remark?: string;
}
