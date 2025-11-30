import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

export default {

  canDelete(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.DRAFT.name;
  },

  canEdit(factory: FactoryDto) {
    return true;
  },

  canDisable(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.ENABLED.name;
  },

  canEnable(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.DISABLED.name;
  },

  canSubmit(factory: FactoryDto) {
    return !!factory.id && factory.status === PartnerStatus.DRAFT.name;
  },

}

