import { MaterialPriceType } from '@/application/model/enums/MaterialPriceType.ts';
import { MaterialPriceStatus } from '@/application/model/enums/MaterialPriceStatus.ts';

export interface MaterialPriceVo {
  id?: number;
  priceType?: MaterialPriceType;
  priceTypeLabel?: string;
  customerId?: number;
  customerShortName?: string;
  price?: number;
  currency?: string;
  status?: MaterialPriceStatus;
  customer?: {
    id?: number;
    shortName?: string;
  };
}