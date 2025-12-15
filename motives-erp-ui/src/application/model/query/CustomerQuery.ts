import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export default interface CustomerQuery {
  code?: string;
  name?: string;
  status?: SysDictionary.PartnerStatus;
  deleted?: boolean;
}

