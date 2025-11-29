import {Dictionary} from "@/framework/util/Dictionary.ts";

const SalesOrderType = Dictionary.fromEnums({
  FOREIGN: {name: 'FOREIGN', label: '外贸'},
  DOMESTIC: {name: 'DOMESTIC', label: '内销'}
});

export default SalesOrderType;
