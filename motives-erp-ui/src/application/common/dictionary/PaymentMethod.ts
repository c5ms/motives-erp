import {Dictionary} from "@/framework/util/Dictionary.ts";

const PaymentMethod = Dictionary.fromEntries([
  {code: 'OA', label: '赊账'},
  {code: 'LC', label: '信用证'},
  {code: 'TT', label: '电汇'},
  {code: 'DP', label: '付款交单'},
  {code: 'DA', label: '承兑交单'},
]);

export default PaymentMethod; 
