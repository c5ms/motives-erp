import SysEnums from "@/application/model/SysDictionary.ts";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: SysEnums.PartnerStatus;
}

