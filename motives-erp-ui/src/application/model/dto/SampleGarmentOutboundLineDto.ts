import type { StockDto } from '@/application/model/dto/StockDto.ts';

export interface SampleGarmentOutboundLineDto {
  id?: number;
  orderId?: number;
  stockId?: number;
  stock?: Partial<StockDto>;
  qty?: number;
}
