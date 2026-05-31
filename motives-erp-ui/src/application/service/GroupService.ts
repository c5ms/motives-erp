import type { GroupDto } from '@/application/model/dto/GroupDto';
import { allTrue, isExisting } from '@/framework/util/Checks.ts';

function canDelete(group: GroupDto) {
  return allTrue([isExisting(group.id)]);
}

function canEdit(group: GroupDto) {
  return true;
}

export default {
  canDelete,
  canEdit,
};