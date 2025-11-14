import {Dictionary} from "@/framework/util/Dictionary.ts";

const SalesOrderType = Dictionary.fromEntries([
  {code: 'DOMESTIC', label: '内销'},
  {code: 'EXPORT', label: '出口'}
]);

export default SalesOrderType;
