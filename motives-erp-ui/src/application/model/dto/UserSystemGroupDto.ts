import type { SystemGroupVo } from '../vo/SystemGroupVo';

export interface UserSystemGroupDto {
  id?: number;
  version?: number;
  userId?: number;
  systemGroupIds?: number[];
  systemGroups?: SystemGroupVo[];
  validFrom?: string;
  validTo?: string;
}