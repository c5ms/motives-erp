import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialSampleOrderItemDto } from '@/application/model/dto/MaterialSampleOrderItemDto.ts';

export interface MaterialSampleOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  category?: string;
  applyCategory?: string;
  styleNo?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  customerDesignatedMaterial?: boolean;
  amount?: number;
  quantity?: number;
  expectedDeliveryDate?: string;
  currency?: string;
  businessRemark?: string;
  devRemark?: string;
  status?: string;
  items?: Array<MaterialSampleOrderItemDto>;
}