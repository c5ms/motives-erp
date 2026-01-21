import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface SupplierV2Query {
  name?: string;
  shortName?: string;
  status?: SysDictionary.PartnerStatus;
}
