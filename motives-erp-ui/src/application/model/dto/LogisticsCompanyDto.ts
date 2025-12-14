import type {LogisticsCompanyContactDto} from "./LogisticsCompanyContactDto";

export default interface LogisticsCompanyDto {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  country?: string;
  region?: string;
  legalRepresentative?: string;
  registeredCapital?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  phone?: string;
  fax?: string;
  email?: string;
  bankName?: string;
  bankAddress?: string;
  swiftCode?: string;
  bankAccount?: string;
  remark?: string;
  status?: string;
  contacts?: LogisticsCompanyContactDto[];
}

