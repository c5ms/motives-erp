import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface MaterialPurchaseReceiverDto {
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  contactName?: string;
  contactPhone?: string;
  address?: string;
  remark?: string;
}