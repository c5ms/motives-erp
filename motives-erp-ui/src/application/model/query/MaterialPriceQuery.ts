import { MaterialPriceType } from '@/application/model/enums/MaterialPriceType.ts';
import { MaterialPriceStatus } from '@/application/model/enums/MaterialPriceStatus.ts';

export interface MaterialPriceQuery {
  materialId?: number;
  priceType?: MaterialPriceType;
  customerId?: number;
  status?: MaterialPriceStatus;
}