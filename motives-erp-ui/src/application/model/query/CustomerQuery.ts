import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";

export interface CustomerQuery {
  code?: string;
  name?: string;
  status?: SysDictionary.PartnerStatus;
  deleted?: boolean;
}

