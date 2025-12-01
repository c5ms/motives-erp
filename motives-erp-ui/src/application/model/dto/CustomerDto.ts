import type {CustomerContactDto} from "./CustomerContactDto";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export interface CustomerDto {
  id?: number;
  version?: number;
  code?: string;
  developmentDate?: string | null;
  name?: string;
  nameEn?: string;
  shortName?: string;
  country?: string;
  address?: string;
  addressEn?: string;
  phone?: string;
  email?: string;
  establishmentDate?: string | null;
  remark?: string;
  paymentMethod?: string;
  accountPeriod?: number | null;
  paymentTerm?: string;
  bankName?: string;
  accountNumber?: string;
  swiftCode?: string;
  bankAddress?: string;
  isInsured?: boolean;
  insuranceBuyerCode?: string;
  insuranceRatio?: number | null;
  insuranceLimit?: number | null;
  status?: string;
  disableTime?: string | null;
  contacts?: CustomerContactDto[];
}

