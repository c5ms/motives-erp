import type { CompanyDto } from '@/application/model/dto/CompanyDto.ts';
import type { CusExpDecFeeDto } from '@/application/model/dto/CusExpDecFeeDto.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';

export interface CusExpDecDto {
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
  totalAmount?: number;
  remark?: string;
  totalQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalBoxes?: number;
  totalValue?: number;
  fees?: Array<CusExpDecFeeDto>;
  status?: string;
  packingListFileId?: number;
  packingListFile?: Partial<SysFileDto>;
  invoiceFileId?: number;
  invoiceFile?: Partial<SysFileDto>;
  contractFileId?: number;
  contractFile?: Partial<SysFileDto>;
  customsFormFileId?: number;
  customsFormFile?: Partial<SysFileDto>;
}