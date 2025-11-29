import {PartnerStatus} from "@/application/common/enums";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: PartnerStatus;
}

