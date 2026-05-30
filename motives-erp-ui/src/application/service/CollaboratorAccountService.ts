import type { CollaboratorAccountDto } from '@/application/model/dto/CollaboratorAccountDto';
import CollaboratorAccountStatus from '@/application/model/enums/CollaboratorAccountStatus';
import { allTrue, isExisting, isStatusEqual } from '@/framework/util/Checks.ts';

function canEnable(account: CollaboratorAccountDto) {
  return allTrue([isExisting(account.id), isStatusEqual(account.status, CollaboratorAccountStatus.DISABLED)]);
}

function canDisable(account: CollaboratorAccountDto) {
  return allTrue([isExisting(account.id), isStatusEqual(account.status, CollaboratorAccountStatus.ENABLED)]);
}

function canDelete(account: CollaboratorAccountDto) {
  return allTrue([isExisting(account.id), isStatusEqual(account.status, CollaboratorAccountStatus.DISABLED)]);
}

export default {
  canEnable,
  canDisable,
  canDelete,
};