import {PartnerStatus} from "@/application/common/enums";

export interface CustomerQuery {
  code?: string;
  name?: string;
  status?: PartnerStatus;
  deleted?: boolean;
}

