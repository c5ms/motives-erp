import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CusExpRequestGoodDto } from '@/application/model/dto/CusExpRequestGoodDto.ts';

export interface CusExpRequestDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  no?: string;
  invoiceNos?: Array<string>;
  companyId?: number;
  companyVo?: Partial<CompanyDto>;
  currency?: string;
  exchangeRate?: number;
  cusExpDecId?: number;
  status?: string;
  goods?: Array<CusExpRequestGoodDto>;
}