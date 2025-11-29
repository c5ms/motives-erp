import type {SupplierContactDto} from "./SupplierContactDto";
import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export interface SupplierDto {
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
  status?: PartnerStatus;
  contacts?: SupplierContactDto[];
}

