import type ForwarderDto from "@/application/model/dto/ForwarderDto.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canDelete(forwarder: ForwarderDto) {
  return allTrue([
    isExisting(forwarder.id),
    isStatusEqual(forwarder.status, PartnerStatus.DRAFT),
  ]);
}

function canEdit(forwarder: ForwarderDto) {
  return true;
}

function canDisable(forwarder: ForwarderDto) {
  return allTrue([
    isExisting(forwarder.id),
    isStatusEqual(forwarder.status, PartnerStatus.ENABLED),
  ]);
}

function canEnable(forwarder: ForwarderDto) {
  return allTrue([
    isExisting(forwarder.id),
    isStatusEqual(forwarder.status, PartnerStatus.DISABLED),
  ]);
}

function canSubmit(forwarder: ForwarderDto) {
  return allTrue([
    isExisting(forwarder.id),
    isStatusEqual(forwarder.status, PartnerStatus.DRAFT),
  ]);
}

export default {
  canDelete,
  canEdit,
  canDisable,
  canEnable,
  canSubmit,
};
