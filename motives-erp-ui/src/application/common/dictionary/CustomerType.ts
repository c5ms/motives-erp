import {Dictionary} from "@/framework/util/Dictionary.ts";

const customerType = Dictionary.fromEntries([
  {code: "DRAFT", label: "草稿", type: "primary"},
  {code: "ENABLED", label: "已启用", type: "success"},
  {code: "DISABLED", label: "已禁用", type: "danger"},
]);

export default customerType;


