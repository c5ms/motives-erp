import type { CustomerDto } from '@/application/model/dto/CustomerDto.ts';

export interface StyleDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  customerId?: number;
  customer?: Partial<CustomerDto>;
  customerStyleNo?: string;
  styleSeason?: string;
  styleYear?: number;
  styleName?: string;
  status?: string;
  styleDescription?: string;
  remark?: string;
  styleImageUrl?: string;
}