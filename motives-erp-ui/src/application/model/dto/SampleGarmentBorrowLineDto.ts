import type { StockDto } from '@/application/model/dto/StockDto.ts';

export interface SampleGarmentBorrowLineDto {
  id?: number;
  orderId?: number;
  stockId?: number;
  stock?: Partial<StockDto>;
  borrowQty?: number;
  returnedQty?: number;
  lostQty?: number;
  unreturnedQty?: number;
}
