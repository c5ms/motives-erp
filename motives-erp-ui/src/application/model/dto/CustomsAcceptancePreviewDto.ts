import type { CusDeclareHeadDto } from './CusDeclareHeadDto';

export interface CustomsAcceptancePreviewDto {
  goodType?: 'MATERIAL' | 'BULK';
  groupInvoiceNo?: string;
  groupSplitLabel?: string;
  groupEmlHeadId?: number;
  invoiceNo?: string;
  head?: CusDeclareHeadDto;
}