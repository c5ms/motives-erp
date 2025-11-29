import {Dictionary} from "@/framework/util/Dictionary.ts";

const SalesOrderType = Dictionary.fromEnums({
  FOREIGN: {label: '外贸'},
  DOMESTIC: {label: '内销'}
});

export default SalesOrderType;
