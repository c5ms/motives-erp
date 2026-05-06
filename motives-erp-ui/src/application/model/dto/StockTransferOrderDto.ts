import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface StockTransferOrderDto {
  id?: number;
  no?: string;
  originalFactoryId?: number;
  originalFactory?: Partial<FactoryDto>;
  receiveFactoryId?: number;
  receiveFactory?: Partial<FactoryDto>;
  status?: string;
  remark?: string;
  createAt?: string;
  updateAt?: string;
}
