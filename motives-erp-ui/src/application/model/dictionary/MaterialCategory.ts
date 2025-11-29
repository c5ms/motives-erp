import {Dictionary} from "@/framework/util/Dictionary.ts";

const MaterialCategory = Dictionary.fromEnums({
  FABRIC:  {code: "FABRIC", label: "面料", type: "primary"},
  ACCESSORY: {code: "ACCESSORY", label: "辅料", type: "primary",},
})

export default MaterialCategory;

