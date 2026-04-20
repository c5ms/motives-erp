import type { StyleDto } from '@/application/model/dto/StyleDto';
import StyleStatus from '@/application/model/enums/StyleStatus.ts';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEdit(style: StyleDto) {
  return true;
}

function canDelete(style: StyleDto) {
  return allTrue([isExisting(style?.id), isStatusEqual(style?.status, StyleStatus.DRAFT)]);
}

function canSubmit(style: StyleDto) {
  return allTrue([isExisting(style?.id), isStatusEqual(style?.status, StyleStatus.DRAFT)]);
}

function canEnable(style: StyleDto) {
  return allTrue([isExisting(style?.id), isStatusEqual(style?.status, StyleStatus.DISABLED)]);
}

function canDisable(style: StyleDto) {
  return allTrue([isExisting(style?.id), isStatusEqual(style?.status, StyleStatus.ENABLED)]);
}

export default {
  canEdit,
  canDelete,
  canSubmit,
  canEnable,
  canDisable,
};
