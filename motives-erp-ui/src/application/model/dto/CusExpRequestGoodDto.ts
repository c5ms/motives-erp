import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface CusExpRequestGoodDto {
  id?: number;
  bulkShipmentId?: number;
  elementSeq?: number;
  customerId?: number;
  customerVo?: Partial<CustomerDto>;
  customsCompany?: string;
  domesticSource?: string;
  warehouseNo?: string;
  factoryId?: number;
  factoryVo?: Partial<FactoryDto>;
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