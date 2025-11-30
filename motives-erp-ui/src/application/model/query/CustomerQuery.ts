import SysEnums from "@/application/model/dictionary/SysDictionary.ts";

export interface CustomerQuery {
  code?: string;
  name?: string;
  status?: SysEnums.PartnerStatus;
  deleted?: boolean;
}

