import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialDevDetailDto } from '@/application/model/dto/MaterialDevDetailDto.ts';
import type { MaterialDevRequirementDto } from '@/application/model/dto/MaterialDevRequirementDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

export interface MaterialDevOrderDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  category?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  season?: string;
  sampleBomId?: number;
  sampleOrderId?: number;
  remark?: string;
  status?: string;
  acceptedAt?: string;
  completedAt?: string;
  requirements?: Array<MaterialDevRequirementDto>;
  details?: Array<MaterialDevDetailDto>;
}
