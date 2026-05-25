import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto';
import { allTrue, isExisting, isZero } from '@/framework/util/Checks.ts';

function canSchedule(order: BulkOrderDto) {
  return allTrue([isExisting(order?.id), isZero(order?.scheduledQty)]);
}

export default {
  canSchedule,
};
