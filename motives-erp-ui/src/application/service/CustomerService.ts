import type { CustomerDto } from "@/application/model/dto/CustomerDto"
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks.ts";

function canEdit(customer: CustomerDto) {
  return true;
}

function canDelete(customer: CustomerDto) {
  return allTrue([
    isExisting(customer.id),
    isStatusEqual(customer.status, PartnerStatus.DRAFT)
  ]);
}

function canSubmit(customer: CustomerDto) {
  return allTrue([
    isExisting(customer?.id),
    isStatusEqual(customer?.status, PartnerStatus.DRAFT)
  ]);
}

function canEnable(customer: CustomerDto) {
  return allTrue([
    isExisting(customer?.id),
    isStatusEqual(customer?.status, PartnerStatus.DISABLED)
  ]);
}

function canDisable(customer: CustomerDto) {
  return allTrue([
    isExisting(customer?.id),
    isStatusEqual(customer?.status, PartnerStatus.ENABLED)
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canEnable,
  canDisable,
};
