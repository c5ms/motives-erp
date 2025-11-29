import {Dictionary} from "@/framework/util/Dictionary.ts";

const SalesOrderExecutionStatus = Dictionary.fromEnums({
  DRAFT: {name: "DRAFT", label: "草稿", type: "primary"},
  EFFECTIVE: {name: "EFFECTIVE", label: "已生效", type: "success"},
});

export default SalesOrderExecutionStatus;

