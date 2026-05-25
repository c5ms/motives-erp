import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import MaterialCheckProgress from '@/application/model/enums/MaterialCheckProgress.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';
import ProductionScheduleStatus from '@/application/model/enums/ProductionScheduleStatus.ts';

function canEdit(schedule: ProductionScheduleDto) {
  return allTrue([isExisting(schedule?.id), isStatusEqual(schedule?.status, ProductionScheduleStatus.DRAFT), isStatusEqual(schedule?.materialCheckProgress, MaterialCheckProgress.PENDING)]);
}

function canDelete(schedule: ProductionScheduleDto) {
  return allTrue([isExisting(schedule?.id), isStatusEqual(schedule?.status, ProductionScheduleStatus.DRAFT), isStatusEqual(schedule?.materialCheckProgress, MaterialCheckProgress.PENDING)]);
}

export default {
  canEdit,
  canDelete,
};
