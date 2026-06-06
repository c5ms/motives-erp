import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';

export interface StyleDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  bulkStyleNo?: string;
  devStyleNo?: string;
  styleSeason?: string;
  styleYear?: number;
  styleName?: string;
  productNameCn?: string;
  productNameEn?: string;
  garmentUnit?: string;
  styleCategory?: string;
  status?: string;
  styleDescription?: string;
  remark?: string;
  hsCode?: string;
  gdsModelDesc?: string;
  customsUnit?: string;
  domesticSource?: string;
  styleImageFileId?: number;
  styleImageFile?: Partial<SysFileDto>;
}
