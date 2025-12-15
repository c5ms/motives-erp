import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface FactoryQuery {
  name?: string;
  shortName?: string;
  status?: SysDictionary.PartnerStatus;
}

