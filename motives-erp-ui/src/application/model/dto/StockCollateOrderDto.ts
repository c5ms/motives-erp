import type { StockCollateOrderItemDto } from '@/application/model/dto/StockCollateOrderItemDto.ts';

export interface StockCollateOrderDto {
  id?: number;
  no?: string;
  planStartDate?: string;
  planEndDate?: string;
  actualEndDate?: string;
  status?: string;
  remark?: string;
  items?: Array<StockCollateOrderItemDto>;
  createAt?: string;
  updateAt?: string;
}
