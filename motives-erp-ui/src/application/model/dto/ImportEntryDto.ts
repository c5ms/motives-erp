import type { SasNptsEmlImgVo } from '../vo/SasNptsEmlImgVo';

export interface ImportEntryDto {
  id?: number;
  version?: number;
  emlImgId?: number;
  emlNo?: string;
  bondedQty?: number;
  emlImgVo?: SasNptsEmlImgVo;
  dclTotalAmt?: number;
}