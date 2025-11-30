import SysEnums from "@/application/model/dictionary/SysDictionary.ts";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: SysEnums.PartnerStatus;
}

