export interface CompanyDto {
  id?: number;
  name?: string;
  shortName?: string;
  nameEn?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  signingLocation?: string;
  phone?: string;
  fax?: string;
  contactPerson?: string;
  email?: string;
  bankName?: string;
  bankAddress?: string;
  swiftCode?: string;
  bankAccount?: string;
  isDefault?: boolean;
  isOverseas?: boolean;
  displayOrder?: number;
  status?: string;
}
