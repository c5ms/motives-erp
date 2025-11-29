import {Dictionary} from "@/framework/util/Dictionary.ts";

const ClauseType = Dictionary.fromEnums({
  SALES_CONTRACT: {label: '销售合同'},
  PRODUCTION_CONTRACT: {label: '加工合同'},
  PURCHASE_CONTRACT: {label: '采购合同'}
});

export default ClauseType;

