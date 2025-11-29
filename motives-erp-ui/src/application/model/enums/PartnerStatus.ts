import {Dictionary} from "@/framework/util/Dictionary.ts";

const PartnerStatus = Dictionary.fromEnums({
  DRAFT: {label: "草稿", type: "primary"},
  ENABLED: {label: "已启用", type: "success"},
  DISABLED: {label: "已禁用", type: "danger"},
})  ;

export default PartnerStatus

