import type { SampleUsageDto } from '@/application/model/dto/SampleUsageDto';
import SampleUsageStatus from '@/application/model/enums/SampleUsageStatus.ts';
import { allTrue, isExisting, isStatusEqual, isStatusIn } from '@/framework/util/Checks.ts';

const DRAFT_OR_CANCELED = [SampleUsageStatus.DRAFT, SampleUsageStatus.CANCELED];

function canDelete(usage: SampleUsageDto) {
  return allTrue([isExisting(usage?.id), isStatusIn(usage?.status, DRAFT_OR_CANCELED)]);
}

function canSubmit(usage: SampleUsageDto) {
  return allTrue([isExisting(usage?.id), isStatusIn(usage?.status, DRAFT_OR_CANCELED)]);
}

function canRevoke(usage: SampleUsageDto) {
  return allTrue([isExisting(usage?.id), isStatusEqual(usage?.status, SampleUsageStatus.EFFECTIVE.name)]);
}

function canEdit(usage: SampleUsageDto) {
  return allTrue([isExisting(usage?.id), isStatusIn(usage?.status, DRAFT_OR_CANCELED)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canRevoke,
};
