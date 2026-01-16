import type SupplierContactDto from "./SupplierContactDto";

export default interface SupplierDto {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  isFabric?: boolean;
  isAccessory?: boolean;
  country?: string;
  region?: string;
  category?: string;
  source?: string;
  nature?: string;
  legalRepresentative?: string;
  phone?: string;
  fax?: string;
  email?: string;
  unifiedCode?: string;
  address?: string;
  addressEn?: string;
  registerDate?: string;
  registeredCapital?: number;
  annualSales?: number;
  employeeNumber?: number;
  companyArea?: number;
  remark?: string;
  isGrsCertification?: boolean;
  isOversea?: boolean;
  paymentMethod?: string;
  swiftCode?: string;
  bankName?: string;
  bankAccount?: string;
  bankAddress?: string;
  status?: string;
  contacts?: SupplierContactDto[];
}

