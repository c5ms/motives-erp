import SysEnums from "@/application/model/SysEnums.ts";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: SysEnums.PartnerStatus;
}

