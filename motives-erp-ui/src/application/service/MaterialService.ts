import type {MaterialDto} from "@/application/model/dto/MaterialDto.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";

export default {

  canDelete(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.DRAFT.name;
  },

  canEdit(material: MaterialDto) {
    return true;
  },

  canSubmit(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.DRAFT.name;
  },

  canEnable(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.DISABLED.name;
  },

  canDisable(material: MaterialDto) {
    return !!material.id && material.status === MaterialStatus.ENABLED.name;
  },

}

