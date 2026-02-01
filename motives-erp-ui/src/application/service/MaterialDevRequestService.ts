import type MaterialDevRequestDto from "@/application/model/dto/MaterialDevRequestDto.ts";
import { allTrue, isExisting, isStatusEqual } from "@/framework/util/Checks.ts";
import materialDevRequestStatus from "@/application/model/enums/MaterialDevRequestStatus.ts";

function canStartDevelop(row: MaterialDevRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevRequestStatus.PENDING)]);
}

function canComplete(row: MaterialDevRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevRequestStatus.DEVELOPING)]);
}

/** 仅开发中(DEVELOPING)可取消开发，需求回退为待开发，申请回退为已提交。 */
function canCancelDevelop(row: MaterialDevRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevRequestStatus.DEVELOPING)]);
}

function canRevoke(row: MaterialDevRequestDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevRequestStatus.COMPLETED)]);
}

export default {
  canStartDevelop,
  canComplete,
  canCancelDevelop,
  canRevoke,
};
