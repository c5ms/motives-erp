import {Dictionary} from "@/framework/util/Dictionary.ts";

const PartnerStatus = Dictionary.fromEnums({
  DRAFT: {name: "DRAFT", label: "草稿", type: "primary"},
  ENABLED: {name: "ENABLED", label: "已启用", type: "success"},
  DISABLED: {name: "DISABLED", label: "已禁用", type: "danger"},
})  ;

export default PartnerStatus

