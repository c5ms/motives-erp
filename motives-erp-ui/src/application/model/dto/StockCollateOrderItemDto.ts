import type { StockDto } from '@/application/model/dto/StockDto.ts';

export interface StockCollateOrderItemDto {
  id?: number;
  stockId?: number;
  stock?: Partial<StockDto>;
  quantity?: number;
}
