import {Dictionary} from "@/framework/util/Dictionary.ts";

const ClauseType = Dictionary.fromEntries([
  {code: 'SALES_CONTRACT', label: '销售合同'},
  {code: 'PRODUCTION_CONTRACT', label: '加工合同'},
  {code: 'PURCHASE_CONTRACT', label: '采购合同'}
]);

export default ClauseType;

