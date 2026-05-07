import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';

export interface StyleDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  styleNo?: string;
  styleSeason?: string;
  styleYear?: number;
  styleCategory?: string;
  styleName?: string;
  garmentUnit?: string;
  status?: string;
  styleDescription?: string;
  remark?: string;
  styleImageFileId?: number;
  styleImageFile?: Partial<SysFileDto>;
}
