import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { MaterialDevRecordDto } from '@/application/model/dto/MaterialDevRecordDto.ts';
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
  remark?: string;
  status?: string;
  acceptedAt?: string;
  completedAt?: string;
  requirements?: Array<MaterialDevRequirementDto>;
  records?: Array<MaterialDevRecordDto>;
}
