import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";
import SysEnums from "@/application/model/SysEnums.ts";

export default {

  canDelete(factory: FactoryDto) {
    return !!factory.id && factory.status === SysEnums.PartnerStatus.DRAFT;
  },

  canEdit(factory: FactoryDto) {
    return true;
  },

  canDisable(factory: FactoryDto) {
    return !!factory.id && factory.status === SysEnums.PartnerStatus.ENABLED;
  },

  canEnable(factory: FactoryDto) {
    return !!factory.id && factory.status === SysEnums.PartnerStatus.DISABLED;
  },

  canSubmit(factory: FactoryDto) {
    return !!factory.id && factory.status === SysEnums.PartnerStatus.DRAFT;
  },

}

