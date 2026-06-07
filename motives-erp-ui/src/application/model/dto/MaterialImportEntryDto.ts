import type { SasNptsEmlImgVo } from '../vo/SasNptsEmlImgVo';

export interface MaterialImportEntryDto {
  id?: number;
  version?: number;
  emlImgId?: number;
  emlNo?: string;
  bondedQty?: number;
  currency?: string;
  unitPrice?: number;
  totalAmount?: number;
  emlImgVo?: SasNptsEmlImgVo;
  dclTotalAmt?: number;
}