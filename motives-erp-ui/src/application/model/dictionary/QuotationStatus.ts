import {Dictionary} from "@/framework/util/Dictionary.ts";

const QuotationStatus = Dictionary.fromEnums({
  DRAFT: {label: "草稿",type: "primary", },
  EFFECTIVE: {label: "已生效", type: "success"},
});

export default QuotationStatus;

