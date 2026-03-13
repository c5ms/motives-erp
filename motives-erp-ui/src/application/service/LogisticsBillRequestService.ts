import type { LogisticsBillRequestDto } from "@/application/model/dto/LogisticsBillRequestDto.ts";
import type { LogisticsBillRequestItemDto } from "@/application/model/dto/LogisticsBillRequestItemDto.ts";
import LogisticsBillRequestStatus from "@/application/model/enums/LogisticsBillRequestStatus.ts";
import LogisticsBillRequestItemStatus from "@/application/model/enums/LogisticsBillRequestItemStatus.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canEdit(row: LogisticsBillRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, LogisticsBillRequestStatus.DRAFT)]);
}

function canDelete(row: LogisticsBillRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, LogisticsBillRequestStatus.DRAFT)]);
}

function canSubmit(row: LogisticsBillRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, LogisticsBillRequestStatus.DRAFT)]);
}

function canSubmitLogisticsBill(header: LogisticsBillRequestDto | undefined, item: LogisticsBillRequestItemDto) {
  return allTrue([
    isExisting(header?.id),
    isStatusEqual(header?.status, LogisticsBillRequestStatus.DRAFT),
    !item.status || item.status === LogisticsBillRequestItemStatus.UNCONFIRMED.name,
  ]);
}

function canRevokeLogisticsBill(header: LogisticsBillRequestDto | undefined, item: LogisticsBillRequestItemDto) {
  return allTrue([
    isExisting(header?.id),
    isStatusEqual(header?.status, LogisticsBillRequestStatus.DRAFT),
    item.status === LogisticsBillRequestItemStatus.CONFIRMED.name,
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canSubmitLogisticsBill,
  canRevokeLogisticsBill,
};
