import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface ProductionRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  scheduleCompleted?: boolean;
  productionCompleted?: boolean;
  demand?: number;
  scheduled?: number;
  produced?: number;
  totalAmount?: number;
}