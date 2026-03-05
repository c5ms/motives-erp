import type { ShareBillRequestDto } from "@/application/model/dto/ShareBillRequestDto.ts";
import type { ShareLogisticsBillDto } from "@/application/model/dto/ShareLogisticsBillDto.ts";
import ShareBillRequestStatus from "@/application/model/enums/ShareBillRequestStatus.ts";
import ShareLogisticsBillStatus from "@/application/model/enums/ShareLogisticsBillStatus.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";

function canEdit(row: ShareBillRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, ShareBillRequestStatus.DRAFT)]);
}

function canDelete(row: ShareBillRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, ShareBillRequestStatus.DRAFT)]);
}

function canSubmit(row: ShareBillRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, ShareBillRequestStatus.DRAFT)]);
}

function canSubmitLogisticsBill(header: ShareBillRequestDto | undefined, item: ShareLogisticsBillDto) {
  return allTrue([
    isExisting(header?.id),
    isStatusEqual(header?.status, ShareBillRequestStatus.DRAFT),
    !item.status || item.status === ShareLogisticsBillStatus.UNCONFIRMED.name,
  ]);
}

function canRevokeLogisticsBill(header: ShareBillRequestDto | undefined, item: ShareLogisticsBillDto) {
  return allTrue([
    isExisting(header?.id),
    isStatusEqual(header?.status, ShareBillRequestStatus.DRAFT),
    item.status === ShareLogisticsBillStatus.CONFIRMED.name,
  ]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canSubmitLogisticsBill,
  canRevokeLogisticsBill,
};
