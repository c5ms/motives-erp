import SysEnums from "@/application/model/SysEnums.ts";

export interface CustomerQuery {
  code?: string;
  name?: string;
  status?: SysEnums.PartnerStatus;
  deleted?: boolean;
}

