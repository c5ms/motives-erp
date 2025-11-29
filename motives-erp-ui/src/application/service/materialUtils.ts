import type {MaterialDto} from "@/application/model/dto/MaterialDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(material: MaterialDto) {
    return !!material.id && material.status === SysEnums.MaterialStatus.DRAFT;
  },

  canEdit(material: MaterialDto) {
    return true;
  },

  canSubmit(material: MaterialDto) {
    return !!material.id && material.status === SysEnums.MaterialStatus.DRAFT;
  },

  canEnable(material: MaterialDto) {
    return !!material.id && material.status === SysEnums.MaterialStatus.DISABLED;
  },

  canDisable(material: MaterialDto) {
    return !!material.id && material.status === SysEnums.MaterialStatus.ENABLED;
  },

}

