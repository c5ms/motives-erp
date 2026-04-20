import type { FactoryDto } from '@/application/model/dto/FactoryDto.ts';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto.ts';

export interface WarehouseDto {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  address?: string;
  addressEn?: string;
  contactName?: string;
  contactPhone?: string;
  remark?: string;
  type?: string;
  factoryId?: number;
  factory?: Partial<FactoryDto>;
  forwarderId?: number;
  forwarder?: Partial<ForwarderDto>;
  status?: string;
}
