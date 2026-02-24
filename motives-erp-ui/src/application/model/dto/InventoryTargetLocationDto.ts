import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';

export interface InventoryTargetLocationDto {
  type?: string;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
}