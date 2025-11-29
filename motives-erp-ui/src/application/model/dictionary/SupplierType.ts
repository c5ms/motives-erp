import {Dictionary} from "@/framework/util/Dictionary.ts";

const SupplierType = Dictionary.fromEntries([
  {code: 'FABRIC', label: '面料'},
  {code: 'ACCESSORY', label: '辅料'},
  {code: 'FABRIC_AND_ACCESSORY', label: '面辅料通用'}
])

export default SupplierType;


