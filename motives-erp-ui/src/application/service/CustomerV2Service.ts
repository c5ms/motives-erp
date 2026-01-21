import type CustomerV2Dto from "@/application/model/dto/CustomerV2Dto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canDelete(customer: CustomerV2Dto) {
  return allTrue([
    isExisting(customer.id),
    isStatusEqual(customer.status, PartnerStatus.DRAFT)
  ]);
}

function canEdit(customer: CustomerV2Dto) {
  return true;
}

function canDisable(customer: CustomerV2Dto) {
  return allTrue([
    isExisting(customer.id),
    isStatusEqual(customer.status, PartnerStatus.ENABLED)
  ]);
}

function canEnable(customer: CustomerV2Dto) {
  return allTrue([
    isExisting(customer.id),
    isStatusEqual(customer.status, PartnerStatus.DISABLED)
  ]);
}

function canSubmit(customer: CustomerV2Dto) {
  return allTrue([
    isExisting(customer.id),
    isStatusEqual(customer.status, PartnerStatus.DRAFT)
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
