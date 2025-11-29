import type {FactoryContactDto} from "./FactoryContactDto";
import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export interface FactoryDto {
  id?: number;
  version?: number;
  name?: string;
  nameEn?: string;
  shortName?: string;
  address?: string;
  addressEn?: string;
  country?: string;
  region?: string;
  legalRepresentative?: string;
  phone?: string;
  fax?: string;
  email?: string;
  unifiedCode?: string;
  paymentMethod?: string;
  type?: string;
  cooperationDate?: string;
  remark?: string;
  bank?: string;
  bankAddress?: string;
  bankAccount?: string;
  swiftCode?: string;
  isOversea?: boolean;
  importExportRight?: boolean;
  paymentTerm?: number;
  status?: PartnerStatus;
  contacts?: FactoryContactDto[];
}

