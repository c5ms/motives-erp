import type { BulkBomColorDto } from '@/application/model/dto/BulkBomColorDto.ts';
import type { BulkBomGroupDto } from '@/application/model/dto/BulkBomGroupDto.ts';
import type { BulkBomPoDto } from '@/application/model/dto/BulkBomPoDto.ts';
import type { BulkBomSizeDto } from '@/application/model/dto/BulkBomSizeDto.ts';
import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';

export interface BulkBomDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleId?: number;
  style?: Partial<StyleDto>;
  status?: string;
  remark?: string;
  demandQty?: number;
  completedQty?: number;
  mrpDirty?: boolean;
  mrpCalculatedAt?: string;
  sizes?: Array<BulkBomSizeDto>;
  colors?: Array<BulkBomColorDto>;
  pos?: Array<BulkBomPoDto>;
  groups?: Array<BulkBomGroupDto>;
  images?: Array<Partial<SysFileDto>>;
}
