import type {SupplierDto} from "@/application/model/dto/SupplierDto.ts";

import {PartnerStatus} from "@/application/model/enum/PartnerStatus.ts";

export default {

  canDelete(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT;
  },

  canEdit(supplier: SupplierDto) {
    return true;
  },

  canDisable(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.ENABLED;
  },

  canEnable(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.DISABLED;
  },

  canSubmit(supplier: SupplierDto) {
    return !!supplier.id && supplier.status === PartnerStatus.DRAFT;
  },

}

