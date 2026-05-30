import type { DeptDto } from '@/application/model/dto/DeptDto';
import { allTrue, isExisting } from '@/framework/util/Checks.ts';

function canDelete(dept: DeptDto) {
  return allTrue([isExisting(dept.id)]);
}

function canEdit(dept: DeptDto) {
  return true;
}

export default {
  canDelete,
  canEdit,
};