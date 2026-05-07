import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SampleBomDto } from '@/application/model/dto/SampleBomDto.ts';
import type { SampleOrderChargeDto } from '@/application/model/dto/SampleOrderChargeDto.ts';
import type { SampleOrderItemDto } from '@/application/model/dto/SampleOrderItemDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface SampleOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  deliveryDate?: string;
  remark?: string;
  roundNo?: string;
  requirement?: string;
  chargeCurrency?: string;
  status?: string;
  result?: string;
  type?: string;
  totalChargeAmount?: number;
  totalQuantity?: number;
  receivedQuantity?: number;
  deliveredQuantity?: number;
  items?: Array<SampleOrderItemDto>;
  charges?: Array<SampleOrderChargeDto>;
  boms?: Array<SampleBomDto>;
  isAllBomReady?: boolean;
}
