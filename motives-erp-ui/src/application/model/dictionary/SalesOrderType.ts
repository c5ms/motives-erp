import {Dictionary} from "@/framework/util/Dictionary.ts";

const SalesOrderType = Dictionary.fromEntries([
  {code: 'FOREIGN', label: '外贸'},
  {code: 'DOMESTIC', label: '内销'}
]);

export default SalesOrderType;
