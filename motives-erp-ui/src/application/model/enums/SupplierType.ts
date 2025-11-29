import {Dictionary} from "@/framework/util/Dictionary.ts";

const SupplierType = Dictionary.fromEnums({
  FABRIC: {name: 'FABRIC', label: '面料'},
  ACCESSORY: {name: 'ACCESSORY', label: '辅料'},
  FABRIC_AND_ACCESSORY: {name: 'FABRIC_AND_ACCESSORY', label: '面辅料通用'}
});

export default SupplierType;


