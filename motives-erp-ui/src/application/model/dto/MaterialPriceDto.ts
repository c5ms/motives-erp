import type { MaterialVo } from '@/application/model/vo/MaterialVo';
import type { CustomerVo } from '@/application/model/vo/CustomerVo';
import { MaterialPriceType } from '@/application/model/enums/MaterialPriceType';
import { MaterialPriceStatus } from '@/application/model/enums/MaterialPriceStatus';

export interface MaterialPriceDto {
  id?: number;
  no?: string;
  materialId?: number;
  material?: MaterialVo;
  priceType?: MaterialPriceType;
  customerId?: number;
  customer?: CustomerVo;
  price?: number;
  currency?: string;
  status?: MaterialPriceStatus;
  disabled?: boolean;
  remark?: string;
}