import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: PartnerStatus;
}

