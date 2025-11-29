import {Dictionary} from "@/framework/util/Dictionary.ts";

const MaterialCategory = Dictionary.fromEnums({
  FABRIC: {name: "FABRIC", label: "面料", type: "primary"},
  ACCESSORY: {name: "ACCESSORY", label: "辅料", type: "primary"},
});

export default MaterialCategory;
