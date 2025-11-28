import {Dictionary} from "@/framework/util/Dictionary.ts";

const SalesOrderStatus = Dictionary.fromEntries([
  {code: "DRAFT", label: "草稿", type: "primary"},
  {code: "EFFECTIVE", label: "已生效", type: "success"},
]);

export default SalesOrderStatus;

