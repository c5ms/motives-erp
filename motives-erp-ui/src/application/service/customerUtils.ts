import type {CustomerDto} from "@/application/model/dto/CustomerDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

export default {

  canEdit(customer: CustomerDto) {
    return true;
  },

  canDelete(customer: CustomerDto) {
    return !!customer.id && customer.status === PartnerStatus.DRAFT.name;
  },

  canSubmit(customer: CustomerDto) {
    return !!customer?.id && customer?.status === PartnerStatus.DRAFT.name;
  },

  canEnable(customer: CustomerDto) {
    return !!customer?.id && customer?.status === PartnerStatus.DISABLED.name;
  },

  canDisable(customer: CustomerDto) {
    return !!customer?.id && customer?.status === PartnerStatus.ENABLED.name;
  },
};



