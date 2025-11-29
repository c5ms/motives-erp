import type {CustomerDto} from "@/application/model/dto/CustomerDto";
import {PartnerStatus} from "@/application/common/enums.ts";

export default {

  canEdit(customer: CustomerDto) {
    return true;
  },

  canDelete(customer: CustomerDto) {
    return !!customer.id && customer.status === PartnerStatus.DRAFT;
  },

  canSubmit(customer: CustomerDto) {
    return !!customer?.id && customer?.status === PartnerStatus.DRAFT;
  },

  canEnable(customer: CustomerDto) {
    return !!customer?.id && customer?.status === PartnerStatus.DISABLED;
  },

  canDisable(customer: CustomerDto) {
    return !!customer?.id && customer?.status === PartnerStatus.ENABLED;
  },
};



