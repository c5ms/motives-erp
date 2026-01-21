import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface FactoryV2Query {
  name?: string;
  shortName?: string;
  status?: SysDictionary.PartnerStatus;
}
