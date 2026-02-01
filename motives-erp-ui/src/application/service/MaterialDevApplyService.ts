import type MaterialDevApplyDto from "@/application/model/dto/MaterialDevApplyDto.ts";
import { allTrue, anyTrue, isExisting, isNew, isStatusEqual } from "@/framework/util/Checks.ts";
import materialDevApplyStatus from "@/application/model/enums/MaterialDevApplyStatus.ts";

function canEdit(row: MaterialDevApplyDto) {
  return anyTrue([
    isNew(row?.id),
    isStatusEqual(row?.status, materialDevApplyStatus.DRAFT),
  ]);
}

function canDelete(row: MaterialDevApplyDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevApplyStatus.DRAFT)]);
}

function canSubmit(row: MaterialDevApplyDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevApplyStatus.DRAFT)]);
}

/** 仅已提交(SUBMITTED)可撤销提交，回退为草稿并删除关联开发需求。 */
function canRevoke(row: MaterialDevApplyDto) {
  return allTrue([isExisting(row?.id), isStatusEqual(row?.status, materialDevApplyStatus.SUBMITTED)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
