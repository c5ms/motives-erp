import type {ThirdCompanyContactDto} from "./ThirdCompanyContactDto";

export default interface ThirdCompanyDto {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  country?: string;
  region?: string;
  legalRepresentative?: string;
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
  contacts?: ThirdCompanyContactDto[];
}
