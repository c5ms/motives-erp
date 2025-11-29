import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export interface CustomerQuery {
  code?: string;
  name?: string;
  status?: PartnerStatus;
  deleted?: boolean;
}

