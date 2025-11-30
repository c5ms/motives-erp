import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: SysDictionary.PartnerStatus;
}

