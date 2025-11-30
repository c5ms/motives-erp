import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export interface SupplierQuery {
  name?: string;
  shortName?: string;
  isFabric?: boolean;
  isAccessory?: boolean;
  country?: string;
  region?: string;
  category?: string;
  source?: string;
  nature?: string;
  isGrsCertification?: boolean;
  isOversea?: boolean;
  status?: SysDictionary.PartnerStatus;
}

