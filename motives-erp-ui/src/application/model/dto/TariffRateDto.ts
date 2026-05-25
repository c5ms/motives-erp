export interface TariffRateDto {
  id?: number;
  country?: string;
  effectiveDate?: string;
  expiryDate?: string;
  taxType?: string;
  rate?: number;
  remark?: string;
}